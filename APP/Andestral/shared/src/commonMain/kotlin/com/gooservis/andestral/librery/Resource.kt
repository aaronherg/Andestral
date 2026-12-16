package com.gooservis.andestral.librery

enum class ResourceErrorType {
    CONNECTION,
    SESION,
    GENERAL
}

sealed class Resource<T>(
    val data: T? = null,
    val message: String? = null
) {
    class Success<T>(data: T) : Resource<T>(data)

    class Error<T>(
        message: String,
        data: T? = null,
        val type: ResourceErrorType = ResourceErrorType.GENERAL
    ) : Resource<T>(data, message)

    class Loading<T>(data: T? = null) : Resource<T>(data)
}
