package ir.cctvacademy.nativeapp.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.cctvacademy.nativeapp.data.SettingsRepository
import ir.cctvacademy.nativeapp.pictures.PictureRepository
import ir.cctvacademy.nativeapp.pictures.UserPicture
import ir.cctvacademy.nativeapp.pictures.importAsWebp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A picture of the lesson: shipped with the app, or added on this phone ([added] is then set). */
internal data class LessonPicture(
    val key: String,
    val title: String,
    val topicId: String,
    val number: Int?,
    val added: UserPicture? = null
)

@Composable
internal fun rememberLessonPictures(topicId: String): List<LessonPicture> {
    val context = LocalContext.current
    val bundled = remember(topicId) { loadTopicPictures(context) }
    val repository = remember(context) { PictureRepository.get(context) }
    val added by repository.pictures.collectAsStateWithLifecycle()
    val removed by repository.removed.collectAsStateWithLifecycle()
    return remember(bundled, added, removed, topicId) {
        val shipped = bundled[topicId].orEmpty().filterNot { picture ->
            removed.any { it.startsWith("$topicId|") } && runCatching {
                repository.removedKey(topicId, context.assets.open(picture.fileName).use { it.readBytes() }) in removed
            }.getOrDefault(false)
        }
        val shippedNumbers = shipped.map { it.number }.toSet()
        shipped.map { LessonPicture(it.fileName, it.title, topicId, it.number) } +
            added.filter { it.topicId == topicId && it.number !in shippedNumbers }
                .map { LessonPicture(it.id, it.title, topicId, it.number, it) }
    }
}

@Composable
internal fun TopicPictures(pictures: List<LessonPicture>) {
    val context = LocalContext.current
    val repository = remember(context) { PictureRepository.get(context) }
    val messages by repository.messages.collectAsStateWithLifecycle()
    var zoomed by remember { mutableStateOf<ImageBitmap?>(null) }
    var deleting by remember { mutableStateOf<LessonPicture?>(null) }
    val settings = remember(context) { SettingsRepository(context.applicationContext) }
    val canDelete by settings.pictureDeleteButton.collectAsState(initial = false)
    fun delete(picture: LessonPicture) {
        val webp = runCatching {
            picture.added?.let { repository.store.file(it).readBytes() }
                ?: context.assets.open(picture.key).use { it.readBytes() }
        }.getOrNull() ?: return
        repository.delete(picture.key, picture.topicId, webp, picture.added?.id, picture.number.takeIf { picture.added == null })
    }
    var askToken by remember { mutableStateOf<UserPicture?>(null) }
    Column(Modifier.testTag("topic-pictures"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        pictures.forEach { picture ->
            key(picture.key) {
            val bitmap = remember(picture.key) {
                runCatching {
                    val own = picture.added
                    val decoded = if (own == null) context.assets.open(picture.key).use { BitmapFactory.decodeStream(it) }
                    else BitmapFactory.decodeFile(repository.store.file(own).path)
                    decoded?.asImageBitmap()
                }.getOrNull()
            }
            if (bitmap != null) Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        bitmap = bitmap, contentDescription = picture.title,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).clickable(onClickLabel = "بزرگ‌نمایی") { zoomed = bitmap },
                        contentScale = ContentScale.Fit
                    )
                    Text(picture.title, style = MaterialTheme.typography.bodyMedium)
                    val own = picture.added
                    val status = messages[picture.key] ?: own?.let {
                        if (it.number == null) "هنوز به GitHub ارسال نشده" else "در GitHub ذخیره شد"
                    }
                    status?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary) }
                    val unsent = own != null && own.number == null
                    if (unsent || canDelete) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (own != null && own.number == null) {
                                TextButton(onClick = { repository.upload(own.id) }) { Text("ارسال") }
                                TextButton(onClick = { askToken = own }) { Text("توکن") }
                            }
                            if (canDelete) TextButton(onClick = { deleting = picture }) { Text("حذف") }
                        }
                    }
                }
            }
            }
        }
    }
    zoomed?.let { ZoomDialog(it) { zoomed = null } }
    deleting?.let { picture ->
        val onGitHub = picture.number != null
        val needsToken = onGitHub && repository.token.isEmpty()
        var token by remember(picture.key) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("حذف تصویر") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (onGitHub) "«${picture.title}» از این درس و از GitHub حذف شود؟" else "«${picture.title}» از این گوشی حذف شود؟")
                    if (needsToken) TokenField(token) { token = it }
                }
            },
            confirmButton = {
                TextButton(enabled = !needsToken || token.isNotBlank(), onClick = {
                    if (needsToken) repository.token = token
                    delete(picture)
                    deleting = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("انصراف") } }
        )
    }
    askToken?.let { own ->
        var token by remember(own.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { askToken = null },
            title = { Text("توکن GitHub") },
            text = { TokenField(token) { token = it } },
            confirmButton = {
                TextButton(enabled = token.isNotBlank(), onClick = { repository.token = token; repository.upload(own.id); askToken = null }) { Text("ذخیره و ارسال") }
            },
            dismissButton = { TextButton(onClick = { askToken = null }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun TokenField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true,
        label = { Text("توکن (یک بار کافی است)") },
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ZoomDialog(bitmap: ImageBitmap, onClose: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Image(
                bitmap = bitmap, contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            val limit = Offset(size.width * (scale - 1f) / 2f, size.height * (scale - 1f) / 2f)
                            val moved = offset + pan
                            offset = Offset(moved.x.coerceIn(-limit.x, limit.x), moved.y.coerceIn(-limit.y, limit.y))
                        }
                    }
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
            )
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "بستن", tint = Color.White) }
        }
    }
}

/** Header button: pick from the gallery, give a caption, then save and send. */
@Composable
internal fun AddPictureButton(topicId: String, topicTitle: String) {
    val context = LocalContext.current
    val repository = remember(context) { PictureRepository.get(context) }
    val scope = rememberCoroutineScope()
    var picked by remember { mutableStateOf<ByteArray?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            runCatching { withContext(Dispatchers.IO) { importAsWebp(context, uri) } }
                .onSuccess { picked = it }
                .onFailure { error = "تصویر خوانده نشد." }
        }
    }
    IconButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "افزودن تصویر")
    }
    picked?.let { bytes ->
        var title by remember(bytes) { mutableStateOf(topicTitle) }
        var token by remember(bytes) { mutableStateOf("") }
        val needsToken = repository.token.isEmpty()
        val preview = remember(bytes) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
        AlertDialog(
            onDismissRequest = { picked = null },
            title = { Text("افزودن تصویر") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    preview?.let { Image(bitmap = it, contentDescription = null, modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp)) }
                    OutlinedTextField(title, { title = it }, label = { Text("عنوان زیر عکس") }, modifier = Modifier.fillMaxWidth())
                    if (needsToken) TokenField(token) { token = it }
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    if (needsToken && token.isNotBlank()) repository.token = token
                    runCatching { repository.add(topicId, title.trim(), bytes) }.onFailure { error = "ذخیرهٔ تصویر ناموفق بود." }
                    picked = null
                }) { Text("ذخیره و ارسال") }
            },
            dismissButton = { TextButton(onClick = { picked = null }) { Text("انصراف") } }
        )
    }
    error?.let { message ->
        AlertDialog(
            onDismissRequest = { error = null },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { error = null }) { Text("باشه") } }
        )
    }
}
