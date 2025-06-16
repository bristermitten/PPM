package me.bristermitten.ppm.util


suspend inline fun <T> runNulling404(crossinline f: suspend () -> T): T? {
	try {
		return f()
	} catch (e: retrofit2.HttpException) {
		if (e.code() == 404) {
			return null
		}
		throw e // rethrow other exceptions
	}
}