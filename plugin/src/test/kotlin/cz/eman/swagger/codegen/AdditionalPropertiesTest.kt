package cz.eman.swagger.codegen

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.openapitools.codegen.CodegenConstants
import org.openapitools.codegen.languages.KotlinClientCodegen as OpenApiKotlinClientCodegen

class AdditionalPropertiesTest : StringSpec({

    "builds the same map as the documented Map configuration" {
        val properties = AdditionalProperties().apply {
            dateLibrary = DateLibrary.STRING
            enumPropertyNaming = EnumPropertyNaming.UPPERCASE
            modelNameSuffix = "Dto"
            apiNameSuffix = "Service"
            generateInfrastructure = false
            emptyDataClasses = false
            composedArrayAsAny = true
            generateAliasAsModel = true
            composedVarsNotRequired = true
            removeMinusTextInHeaderProperty = true
            ignoreEndpointStartingSlash = true
            generatePrimitiveTypeAlias = false
            arrayAsArrayList = false
            apiPackage = "cz.mypackage.service"
            modelPackage = "cz.mypackage.model"
            removeOperationParams = listOf("X-Access-Token", "Accept-Language")
        }

        properties.toMap() shouldBe mapOf(
            "dateLibrary" to "string",
            "enumPropertyNaming" to "UPPERCASE",
            "modelNameSuffix" to "Dto",
            "apiNameSuffix" to "Service",
            "generateInfrastructure" to false,
            "emptyDataClasses" to false,
            "composedArrayAsAny" to true,
            "generateAliasAsModel" to true,
            "composedVarsNotRequired" to true,
            "removeMinusTextInHeaderProperty" to true,
            "ignoreEndpointStartingSlash" to true,
            "generatePrimitiveTypeAlias" to false,
            "arrayAsArrayList" to false,
            "apiPackage" to "cz.mypackage.service",
            "modelPackage" to "cz.mypackage.model",
            "removeOperationParams" to listOf("X-Access-Token", "Accept-Language"),
        )
    }

    "contains only the properties that were set" {
        AdditionalProperties().toMap().shouldBeEmpty()
        AdditionalProperties().apply { dateLibrary = DateLibrary.JAVA8 }.toMap() shouldBe mapOf("dateLibrary" to "java8")
    }

    "setting a property back to null removes it" {
        val properties = AdditionalProperties().apply {
            dateLibrary = DateLibrary.JAVA8
            apiPackage = "cz.mypackage"
        }
        properties.dateLibrary = null

        properties.dateLibrary shouldBe null
        properties.toMap() shouldBe mapOf("apiPackage" to "cz.mypackage")
    }

    "reads typed values back" {
        val properties = AdditionalProperties().apply {
            dateLibrary = DateLibrary.THREETENBP_LOCALDATETIME
            enumPropertyNaming = EnumPropertyNaming.SNAKE_CASE
            removeOperationParams = listOf("ETag")
        }

        properties.dateLibrary shouldBe DateLibrary.THREETENBP_LOCALDATETIME
        properties.enumPropertyNaming shouldBe EnumPropertyNaming.SNAKE_CASE
        properties.removeOperationParams shouldBe listOf("ETag")
        properties.apiPackage shouldBe null
    }

    "passes options without a typed property through by name" {
        val properties = AdditionalProperties().apply {
            dateLibrary = DateLibrary.STRING
            property("serializationLibrary", "moshi")
            property("moshiCodeGen", true)
        }

        properties.toMap() shouldBe mapOf(
            "dateLibrary" to "string",
            "serializationLibrary" to "moshi",
            "moshiCodeGen" to true,
        )
    }

    "offers exactly the date libraries the generator supports" {
        DateLibrary.values().map { it.value } shouldBe
            OpenApiKotlinClientCodegen.DateLibrary.values().map { it.value }
    }

    "offers exactly the enum property naming styles the generator supports" {
        EnumPropertyNaming.values().map { it.value } shouldBe
            CodegenConstants.ENUM_PROPERTY_NAMING_TYPE.values().map { it.name }
    }
})
