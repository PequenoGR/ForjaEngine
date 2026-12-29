package com.forjaengine.coremodel

import java.io.File

inline fun <reified T : Throwable> expectFailure(block: () -> Unit): T {
    try {
        block()
    } catch (error: Throwable) {
        if (error is T) return error
        throw AssertionError(
            "Esperava ${T::class.java.simpleName} mas veio ${error::class.java.simpleName}",
            error,
        )
    }
    throw AssertionError("Esperava ${T::class.java.simpleName} mas nada foi lancado")
}

fun deleteRecursively(file: File) {
    if (file.isDirectory) {
        file.listFiles()?.forEach { child -> deleteRecursively(child) }
    }
    file.delete()
}
