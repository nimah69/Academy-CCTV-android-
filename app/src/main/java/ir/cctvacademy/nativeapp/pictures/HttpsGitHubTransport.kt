package ir.cctvacademy.nativeapp.pictures

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** The only network code in the app: authenticated calls to this project's repository. */
class HttpsGitHubTransport(private val token: String) : GitHubTransport {
    override fun call(method: String, path: String, body: JSONObject?): GitHubResponse {
        val connection = URL("https://api.github.com/repos/nimah69/Academy-CCTV-android-/$path").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 20_000
            connection.readTimeout = 60_000
            connection.useCaches = false
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status < 400) connection.inputStream else connection.errorStream
            return GitHubResponse(status, stream?.bufferedReader()?.use { it.readText() }.orEmpty())
        } finally {
            connection.disconnect()
        }
    }
}
