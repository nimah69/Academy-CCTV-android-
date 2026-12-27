package ir.cctvacademy.nativeapp.pictures

import java.io.File
import java.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GitHubPictureUploaderTest {
    private class FakeGitHub(var rejections: Int = 0, val files: JSONArray = JSONArray()) : GitHubTransport {
        var catalog = """[{"num": 1, "title": "قدیمی", "topics": ["t109"]}]"""
        var tree = JSONArray()
        var commits = 0

        override fun call(method: String, path: String, body: JSONObject?): GitHubResponse {
            fun ok(value: Any) = GitHubResponse(200, value.toString())
            return when {
                path == "git/blobs" -> ok(JSONObject().put("sha", "blob1"))
                path == "git/ref/heads/main" -> ok(JSONObject().put("object", JSONObject().put("sha", "head")))
                path == "git/commits/head" -> ok(JSONObject().put("tree", JSONObject().put("sha", "base")))
                path.startsWith("contents/Pics?") -> ok(files)
                path.startsWith("contents/Pics/images.json") ->
                    ok(JSONObject().put("content", Base64.getMimeEncoder().encodeToString(catalog.toByteArray())))
                path == "git/trees" -> { tree = body!!.getJSONArray("tree"); ok(JSONObject().put("sha", "new")) }
                path == "git/commits" -> { commits++; ok(JSONObject().put("sha", "c$commits")) }
                method == "PATCH" -> if (rejections-- > 0) GitHubResponse(422, "{}") else ok(JSONObject())
                else -> GitHubResponse(404, "{}")
            }
        }

        fun entry(path: String) = (0 until tree.length()).map { tree.getJSONObject(it) }.firstOrNull { it.getString("path") == path }
    }

    private fun file(name: String, sha: String) = JSONObject().put("name", name).put("sha", sha)

    @Test
    fun appPicturesStartAt198AndKeepExistingEntries() {
        val github = FakeGitHub(files = JSONArray().put(file("001.webp", "a")))
        assertEquals(198, GitHubPictureUploader(github).upload(byteArrayOf(1), "تازه", "t92"))
        assertEquals("blob1", github.entry("Pics/198.webp")!!.getString("sha"))
        val catalog = JSONArray(github.entry("Pics/images.json")!!.getString("content"))
        assertEquals(2, catalog.length())
        assertEquals("t92", catalog.getJSONObject(1).getJSONArray("topics").getString(0))
    }

    @Test
    fun movedBranchIsRetried() {
        val github = FakeGitHub(rejections = 1)
        GitHubPictureUploader(github).upload(byteArrayOf(1), "a", "t1")
        assertEquals(2, github.commits)
    }

    @Test
    fun retryingAStoredPictureDoesNotDuplicateIt() {
        val github = FakeGitHub(files = JSONArray().put(file("200.webp", "blob1")))
        assertEquals(200, GitHubPictureUploader(github).upload(byteArrayOf(1), "a", "t1"))
        assertEquals(null, github.entry("Pics/201.webp"))
    }

    @Test
    fun blobShaMatchesGit() {
        assertEquals("e69de29bb2d1d6434b8b29ae775ad8c2e48c5391", gitBlobSha(byteArrayOf()))
    }

    @Test
    fun removingTheLastLessonDeletesEntryAndFile() {
        val github = FakeGitHub(files = JSONArray().put(file("001.webp", "a")))
        GitHubPictureUploader(github).remove(1, "t109", "a")
        assertEquals(true, github.entry("Pics/001.webp")!!.isNull("sha"))
        assertEquals(0, JSONArray(github.entry("Pics/images.json")!!.getString("content")).length())
        assertEquals(1, github.commits)
    }

    @Test
    fun removingFromOneOfTwoLessonsKeepsTheFile() {
        val github = FakeGitHub(files = JSONArray().put(file("001.webp", "a")))
        github.catalog = """[{"num": 1, "title": "x", "topics": ["t1", "t2"]}]"""
        GitHubPictureUploader(github).remove(1, "t1", "a")
        assertEquals(null, github.entry("Pics/001.webp"))
        val catalog = JSONArray(github.entry("Pics/images.json")!!.getString("content"))
        assertEquals("[\"t2\"]", catalog.getJSONObject(0).getJSONArray("topics").toString())
    }

    @Test
    fun aReusedNumberIsLeftAlone() {
        val github = FakeGitHub(files = JSONArray().put(file("001.webp", "other")))
        GitHubPictureUploader(github).remove(1, "t109", "a")
        assertEquals(0, github.commits)
    }

    @Test
    fun rejectedTokenIsReported() {
        val error = assertThrows(GitHubException::class.java) {
            GitHubPictureUploader({ _, _, _ -> GitHubResponse(401, "{}") }).upload(byteArrayOf(1), "a", "t1")
        }
        assertEquals(401, error.status)
    }

    @Test
    fun storeKeepsPicturesAcrossInstances() {
        val dir = File(System.getProperty("java.io.tmpdir"), "pictures-${System.nanoTime()}")
        val picture = UserPictureStore(dir).add("t92", "عنوان", byteArrayOf(1, 2))
        UserPictureStore(dir).markUploaded(picture.id, 198)
        assertEquals(listOf(picture.copy(number = 198)), UserPictureStore(dir).list())
        UserPictureStore(dir).delete(picture.id)
        assertEquals(emptyList<UserPicture>(), UserPictureStore(dir).list())
        dir.deleteRecursively()
    }
}
