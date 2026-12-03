package cz.eman.swagger.codegen

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import java.io.File
import java.nio.file.Files

class AdditionalPropertiesFunctionalTest : StringSpec({

    val spec = """
        openapi: 3.0.1
        info:
          title: Pets
          version: 1.0.0
        paths: {}
        components:
          schemas:
            Pet:
              type: object
              properties:
                bornAt:
                  type: string
                  format: date-time
    """.trimIndent()

    fun runBuild(buildFileName: String, buildScript: String, vararg tasks: String): File {
        val projectDir = Files.createTempDirectory("additional-properties").toFile()
        File(projectDir, "settings.gradle.kts").writeText("rootProject.name = \"dsl\"")
        File(projectDir, "gradle.properties").writeText("org.gradle.jvmargs=-Xmx512m")
        File(projectDir, "openapi").mkdirs()
        File(projectDir, "openapi/pets.yaml").writeText(spec)
        File(projectDir, buildFileName).writeText(buildScript)

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withTestKitDir(File("build/testkit").absoluteFile)
            .withPluginClasspath()
            .withArguments(*tasks, "--configuration-cache")
            .build()
        tasks.forEach { result.task(":$it")?.outcome shouldBe TaskOutcome.SUCCESS }
        return projectDir
    }

    fun File.generatedModel(outputFolderName: String, className: String) =
        walk().first { it.path.contains("/build/openapi/$outputFolderName/") && it.name == "$className.kt" }.readText()

    "Kotlin DSL configures global and task additional properties" {
        val projectDir = runBuild(
            "build.gradle.kts",
            """
            import cz.eman.swagger.codegen.DateLibrary
            import cz.eman.swagger.codegen.SwaggerCodeGenConfig
            import cz.eman.swagger.codegen.SwaggerCodeGenTaskConfig

            plugins {
                id("swagger-codegen")
            }

            configure<SwaggerCodeGenConfig> {
                sourcePath = "${'$'}{project.projectDir.absolutePath}/openapi"
                outputPath = "${'$'}{layout.buildDirectory.get().asFile.absolutePath}/openapi"
                setLibrary("jvm-retrofit2")
                setGeneratorName("cz.eman.swagger.codegen.generator.kotlin.KotlinClientCodegen")

                additionalProperties {
                    dateLibrary = DateLibrary.STRING
                    modelNameSuffix = "Dto"
                    generateInfrastructure = false
                }

                configs = listOf(
                    SwaggerCodeGenTaskConfig("pets.yaml", "global"),
                    SwaggerCodeGenTaskConfig("pets.yaml", "local").additionalProperties {
                        dateLibrary = DateLibrary.JAVA8
                        modelPackage = "cz.mypackage.local"
                    }
                )
            }
            """.trimIndent(),
            "swagger-kotlin-global",
            "swagger-kotlin-local",
        )

        val global = projectDir.generatedModel("global", "PetDto")
        global shouldContain "val bornAt: kotlin.String"

        val local = projectDir.generatedModel("local", "PetDto")
        local shouldContain "package cz.mypackage.local"
        local shouldContain "val bornAt: java.time.OffsetDateTime"
    }

    "Groovy DSL configures global additional properties" {
        val projectDir = runBuild(
            "build.gradle",
            """
            import cz.eman.swagger.codegen.DateLibrary
            import cz.eman.swagger.codegen.SwaggerCodeGenTaskConfig

            plugins {
                id 'swagger-codegen'
            }

            swagger {
                sourcePath = "${'$'}{project.projectDir.absolutePath}/openapi"
                outputPath = "${'$'}{layout.buildDirectory.get().asFile.absolutePath}/openapi"
                setLibrary("jvm-retrofit2")
                setGeneratorName("cz.eman.swagger.codegen.generator.kotlin.KotlinClientCodegen")

                additionalProperties {
                    dateLibrary = DateLibrary.STRING
                    modelNameSuffix = "Dto"
                }

                configs = [new SwaggerCodeGenTaskConfig("pets.yaml", "groovy", null, null)]
            }
            """.trimIndent(),
            "swagger-kotlin-groovy",
        )

        projectDir.generatedModel("groovy", "PetDto") shouldContain "val bornAt: kotlin.String"
    }
})
