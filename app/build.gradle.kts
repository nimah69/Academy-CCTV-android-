plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
 id("com.google.devtools.ksp")
}
android {
 namespace = "ir.cctvacademy.nativeapp"
 compileSdk = 35
 defaultConfig {
  applicationId = "ir.cctvacademy.nativeapp"
  minSdk = 26
  targetSdk = 35
  versionCode = 2
  versionName = "1.0.0"
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  // Optional default for sending pictures, taken from the PICTURES_TOKEN Actions secret; never written in the repository.
  val picturesToken = System.getenv("PICTURES_TOKEN").orEmpty().filter { it.isLetterOrDigit() || it == '_' }
  buildConfigField("String", "PICTURES_TOKEN", "\"$picturesToken\"")
  // A hung UI test must fail with its stack trace instead of stalling the whole CI step.
  testInstrumentationRunnerArguments["timeout_msec"] = "120000"
 }
 // Stable signing key supplied by CI secrets, so a new APK installs over the old one and keeps user data.
 // Without it (local builds, forks) the default debug key is used.
 val keystorePath = System.getenv("SIGNING_KEYSTORE_PATH")
 if (!keystorePath.isNullOrBlank()) {
  val keystorePassword = System.getenv("SIGNING_PASSWORD")
  signingConfigs.getByName("debug") {
   storeFile = file(keystorePath)
   storePassword = keystorePassword
   keyAlias = "academy"
   keyPassword = keystorePassword
  }
 }
 buildTypes {
  release {
   isMinifyEnabled = true
   isShrinkResources = true
   // Same key as debug (the stable CI key when present), so either APK updates the other.
   signingConfig = signingConfigs.getByName("debug")
   proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
  }
 }
 // Topic pictures live in the repository's Pics folder (with images.json) and are packaged as assets.
 // Lesson and appendix data is compiled into the app; the JSON files are only inputs for generation and tests.
 androidResources {
  ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:.*:!CVS:!thumbs.db:!picasa.ini:!*~:appendix*:chapter*:content-samples*"
 }
 sourceSets.getByName("main").assets.srcDir(rootProject.file("Pics"))
 buildFeatures { compose = true; buildConfig = true }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("androidx.navigation:navigation-compose:2.8.5")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
 implementation("androidx.room:room-runtime:2.6.1")
 implementation("androidx.room:room-ktx:2.6.1")
 ksp("androidx.room:room-compiler:2.6.1")
 implementation("androidx.datastore:datastore-preferences:1.1.1")
 testImplementation("junit:junit:4.13.2")
 testImplementation("org.json:json:20240303")
 androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
 androidTestImplementation("androidx.test:runner:1.6.2")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
 debugImplementation("androidx.compose.ui:ui-tooling")
}

// Unit tests read the packaged and generated data files directly. Declaring them as inputs
// stops the build cache from reusing an old green result when those files change or vanish.
tasks.withType<Test>().configureEach {
 inputs.files(fileTree("src/main/assets"), fileTree("../Pics"), file("../source/source-index.json"))
  .withPropertyName("academyTestData")
  .withPathSensitivity(PathSensitivity.RELATIVE)
}
