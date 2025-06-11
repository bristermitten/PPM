package me.bristermitten.ppm.util

import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

fun <T, R> Call<T>.map(f: (T) -> R): Call<R> {
	class MappedCall(private val original: Call<T>, private val transform: (T) -> R) : Call<R> {
		override fun clone(): Call<R> {
			return MappedCall(original.clone(), transform)
		}

		override fun execute(): Response<R> {
			val response = original.execute()
			if (response.isSuccessful) {
				val body = response.body()
				if (body != null) {
					return Response.success(transform(body))
				}
			}
			@Suppress("UNCHECKED_CAST")
			return response as Response<R>
		}

		override fun isExecuted(): Boolean {
			return original.isExecuted
		}

		override fun cancel() {
			original.cancel()
		}

		override fun isCanceled(): Boolean {
			return original.isCanceled
		}

		override fun request(): Request {
			return original.request()
		}

		override fun timeout(): Timeout {
			return original.timeout()
		}

		override fun enqueue(callback: Callback<R>) {
			return original.enqueue(object : Callback<T> {
				override fun onResponse(call: Call<T>, response: Response<T>) {
					if (response.isSuccessful) {
						val body = response.body()
						if (body != null) {
							callback.onResponse(this@MappedCall, Response.success(transform(body)))
						}
					} else {
						@Suppress("UNCHECKED_CAST")
						callback.onResponse(this@MappedCall, response as Response<R>)
					}
				}

				override fun onFailure(call: Call<T>, t: Throwable) {
					callback.onFailure(this@MappedCall, t)
				}
			})
		}
	}

	return MappedCall(this.clone(), f)
}

fun <T> sequenceCalls(calls: List<Call<T>>): Call<List<T>> {
	return object : Call<List<T>> {
		override fun clone(): Call<List<T>> {
			return sequenceCalls(calls.map { it.clone() })
		}

		override fun execute(): Response<List<T>> {
			val results = calls.map { it.execute() }
			val failures = results.filterNot { it.isSuccessful }
			if (failures.isNotEmpty()) {
				val errorMessage = failures.joinToString("\n") { "Call failed with code ${it.code()}: ${it.message()}" }
				return Response.error(500, errorMessage.toResponseBody())
			}
			val bodies = results.mapNotNull { it.body() }
			return Response.success(bodies)
		}

		override fun isExecuted(): Boolean = calls.all { it.isExecuted }

		override fun cancel() = calls.forEach { it.cancel() }

		override fun isCanceled(): Boolean = calls.any { it.isCanceled }

		override fun request(): Request = calls.first().request()

		override fun timeout(): Timeout = calls.first().timeout()

		override fun enqueue(callback: Callback<List<T>>) {
			throw UnsupportedOperationException("Enqueue not supported for sequenceCalls")
		}
	}
}

fun <T> constCall(value: T): Call<T> {
	return object : Call<T> {
		override fun clone(): Call<T> = constCall(value)

		override fun execute(): Response<T> = Response.success(value)

		override fun isExecuted(): Boolean = true

		override fun cancel() {}

		override fun isCanceled(): Boolean = false

		override fun request(): Request = Request.Builder().build()

		override fun timeout(): Timeout = Timeout.NONE

		override fun enqueue(callback: Callback<T>) {
			callback.onResponse(this, Response.success(value))
		}
	}
}