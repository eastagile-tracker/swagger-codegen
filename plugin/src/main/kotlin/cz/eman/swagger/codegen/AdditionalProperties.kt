package cz.eman.swagger.codegen

import cz.eman.swagger.codegen.language.ARRAY_AS_ARRAY_LIST
import cz.eman.swagger.codegen.language.COMPOSED_ARRAY_ANY
import cz.eman.swagger.codegen.language.COMPOSED_VARS_NOT_REQUIRED
import cz.eman.swagger.codegen.language.EMPTY_DATA_CLASS
import cz.eman.swagger.codegen.language.GENERATE_INFRASTRUCTURE_API
import cz.eman.swagger.codegen.language.GENERATE_PRIMITIVE_TYPE_ALIAS
import cz.eman.swagger.codegen.language.REMOVE_ENDPOINT_STARTING_SLASH
import cz.eman.swagger.codegen.language.REMOVE_MINUS_TEXT_FROM_HEADER
import cz.eman.swagger.codegen.language.REMOVE_OPERATION_PARAMS
import org.gradle.api.Action
import org.openapitools.codegen.CodegenConstants
import org.openapitools.codegen.languages.KotlinClientCodegen.DATE_LIBRARY
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * Typed configuration of generator additional properties. It is an alternative to passing a `Map` to
 * [SwaggerCodeGenConfig.setAdditionalProperties] or [SwaggerCodeGenTaskConfig.additionalProperties]:
 *
 * ```kotlin
 * configure<SwaggerCodeGenConfig> {
 *     additionalProperties {
 *         dateLibrary = DateLibrary.STRING
 *         generateInfrastructure = false
 *         property("serializationLibrary", "moshi")
 *     }
 * }
 * ```
 *
 * Only properties that are set are passed to the generator. Options without a typed property can be set using
 * [property].
 *
 * @see SwaggerCodeGenConfig.additionalProperties
 * @see SwaggerCodeGenTaskConfig.additionalProperties
 */
class AdditionalProperties {

    private val values = LinkedHashMap<String, Any>()

    /** Date library used to serialize dates and times. */
    var dateLibrary: DateLibrary? by option(DATE_LIBRARY)

    /** Naming style of enum properties. */
    var enumPropertyNaming: EnumPropertyNaming? by option(CodegenConstants.ENUM_PROPERTY_NAMING)

    /** Generates API infrastructure. */
    var generateInfrastructure: Boolean? by option(GENERATE_INFRASTRUCTURE_API)

    /** Generates empty data classes. (Note: it should not pass Kotlin compilation.) */
    var emptyDataClasses: Boolean? by option(EMPTY_DATA_CLASS)

    /** Generates alias (array, map) as model. */
    var generateAliasAsModel: Boolean? by option(CodegenConstants.GENERATE_ALIAS_AS_MODEL)

    /** Changes array of composed to array of object (kotlin.Any). */
    var composedArrayAsAny: Boolean? by option(COMPOSED_ARRAY_ANY)

    /** Generates aliases to primitives. */
    var generatePrimitiveTypeAlias: Boolean? by option(GENERATE_PRIMITIVE_TYPE_ALIAS)

    /** Makes all variables of composed schemas (oneOf, anyOf) not required (nullable). */
    var composedVarsNotRequired: Boolean? by option(COMPOSED_VARS_NOT_REQUIRED)

    /** Suffix of all model classes. E.g. `Dto` for `UserDto`. */
    var modelNameSuffix: String? by option(CodegenConstants.MODEL_NAME_SUFFIX)

    /** Suffix of all api classes. E.g. `Service` for `UserService`. */
    var apiNameSuffix: String? by option(CodegenConstants.API_NAME_SUFFIX)

    /** Package of the generated api classes. */
    var apiPackage: String? by option(CodegenConstants.API_PACKAGE)

    /** Package of the generated model classes. */
    var modelPackage: String? by option(CodegenConstants.MODEL_PACKAGE)

    /** Removes text minus from header property names. */
    var removeMinusTextInHeaderProperty: Boolean? by option(REMOVE_MINUS_TEXT_FROM_HEADER)

    /** Names of parameters to be removed from API operations. */
    var removeOperationParams: List<String>? by option(REMOVE_OPERATION_PARAMS)

    /** Represents Array as ArrayList. Use with caution. */
    var arrayAsArrayList: Boolean? by option(ARRAY_AS_ARRAY_LIST)

    /** Ignores a starting slash of an endpoint definition. */
    var ignoreEndpointStartingSlash: Boolean? by option(REMOVE_ENDPOINT_STARTING_SLASH)

    /**
     * Sets an additional property that does not have a typed property in this class.
     *
     * @param name of the additional property
     * @param value of the additional property
     */
    fun property(name: String, value: Any) {
        values[name] = value
    }

    /**
     * @return [Map] of the properties that were set, in the form expected by the generator.
     */
    fun toMap(): Map<String, Any> = values.mapValues { (_, value) ->
        when (value) {
            is GeneratorOption -> value.value
            is List<*> -> value.toList()
            else -> value
        }
    }

    private fun <T : Any> option(name: String) = object : ReadWriteProperty<AdditionalProperties, T?> {
        @Suppress("UNCHECKED_CAST")
        override fun getValue(thisRef: AdditionalProperties, property: KProperty<*>): T? = values[name] as T?

        override fun setValue(thisRef: AdditionalProperties, property: KProperty<*>, value: T?) {
            if (value == null) values.remove(name) else values[name] = value
        }
    }

    internal companion object {
        fun from(action: Action<in AdditionalProperties>): Map<String, Any> =
            AdditionalProperties().also { action.execute(it) }.toMap()
    }
}

/**
 * Option of an additional property with a fixed set of [value]s.
 */
interface GeneratorOption {
    val value: String
}

/**
 * Date libraries supported by the generator.
 */
enum class DateLibrary(override val value: String) : GeneratorOption {
    STRING("string"),
    THREETENBP("threetenbp"),
    THREETENBP_LOCALDATETIME("threetenbp-localdatetime"),
    JAVA8("java8"),
    JAVA8_LOCALDATETIME("java8-localdatetime")
}

/**
 * Naming styles of enum properties.
 */
enum class EnumPropertyNaming(override val value: String) : GeneratorOption {
    CAMEL_CASE("camelCase"),
    PASCAL_CASE("PascalCase"),
    SNAKE_CASE("snake_case"),
    ORIGINAL("original"),
    UPPERCASE("UPPERCASE")
}
