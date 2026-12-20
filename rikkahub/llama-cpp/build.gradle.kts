plugins {
    id("rikkahub.android.library")
}

android {
    namespace = "me.rerere.llamacpp"

    sourceSets {
        getByName("main") {
            // Native libraries are built by the CI workflow with the snapdragon toolchain
            // image (CPU + OpenCL + Hexagon) and copied here before :app:assembleGithubRelease;
            // nothing is compiled by Gradle for this module.
            jniLibs.directories.add("src/main/jniLibs")
        }
    }
}
