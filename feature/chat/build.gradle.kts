plugins {
    id("convention.android.lib")
    id("convention.deps.core")
    id("convention.deps.compose")
    //id("convention.room")
    id("convention.network")
    id("convention.koin")
    id("convention.socketio")
}


android {
    namespace = "com.talki.feature.chat"
}

dependencies {
    implementation(project(":feature:auth"))
}