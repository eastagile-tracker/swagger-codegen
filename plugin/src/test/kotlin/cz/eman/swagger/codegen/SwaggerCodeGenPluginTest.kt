package cz.eman.swagger.codegen

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import org.gradle.api.Project
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder

class SwaggerCodeGenPluginTest : StringSpec({

    fun evaluate(configure: SwaggerCodeGenConfig.() -> Unit): Project {
        val project = ProjectBuilder.builder().build()
        project.pluginManager.apply(SwaggerCodeGenPlugin::class.java)
        project.extensions.getByType(SwaggerCodeGenConfig::class.java).configure()
        (project as ProjectInternal).evaluate()
        return project
    }

    fun Project.taskProperties(outputFolderName: String): Map<String, Any> =
        (tasks.getByName("swagger-kotlin-$outputFolderName") as SwaggerCodeGenTask).additionalProperties.get()

    "global DSL properties reach every generator task" {
        val project = evaluate {
            additionalProperties {
                it.dateLibrary = DateLibrary.STRING
                it.generateInfrastructure = false
            }
            configs = listOf(SwaggerCodeGenTaskConfig("first.yaml", "first"), SwaggerCodeGenTaskConfig("second.yaml", "second"))
        }

        project.taskProperties("first") shouldBe mapOf("dateLibrary" to "string", "generateInfrastructure" to false)
        project.taskProperties("second") shouldBe mapOf("dateLibrary" to "string", "generateInfrastructure" to false)
    }

    "task DSL properties override global ones for that task only" {
        val project = evaluate {
            additionalProperties { it.dateLibrary = DateLibrary.STRING }
            configs = listOf(
                SwaggerCodeGenTaskConfig("first.yaml", "first").additionalProperties {
                    it.dateLibrary = DateLibrary.JAVA8
                    it.apiPackage = "cz.mypackage.first"
                },
                SwaggerCodeGenTaskConfig("second.yaml", "second"),
            )
        }

        project.taskProperties("first") shouldBe mapOf("dateLibrary" to "java8", "apiPackage" to "cz.mypackage.first")
        project.taskProperties("second") shouldBe mapOf("dateLibrary" to "string")
    }

    "DSL and Map configuration can be combined" {
        val project = evaluate {
            setAdditionalProperties(mutableMapOf("serializationLibrary" to "moshi", "dateLibrary" to "millis"))
            additionalProperties { it.dateLibrary = DateLibrary.STRING }
            configs = listOf(
                SwaggerCodeGenTaskConfig(
                    "first.yaml",
                    "first",
                    additionalProperties = mapOf("modelNameSuffix" to "Dto"),
                ).additionalProperties { it.apiPackage = "cz.mypackage.first" },
            )
        }

        project.taskProperties("first") shouldBe mapOf(
            "serializationLibrary" to "moshi",
            "dateLibrary" to "string",
            "modelNameSuffix" to "Dto",
            "apiPackage" to "cz.mypackage.first",
        )
    }

    "Map configuration keeps working unchanged" {
        val project = evaluate {
            setAdditionalProperties(mutableMapOf("dateLibrary" to "string"))
            configs = listOf(
                SwaggerCodeGenTaskConfig("first.yaml", "first", additionalProperties = mapOf("dateLibrary" to "java8")),
                SwaggerCodeGenTaskConfig("second.yaml", "second"),
            )
        }

        project.taskProperties("first") shouldBe mapOf("dateLibrary" to "java8")
        project.taskProperties("second") shouldBe mapOf("dateLibrary" to "string")
    }
})
