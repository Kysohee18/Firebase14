package com.example.firebase14.repository

import android.app.Application

interface ContainerApp {
    val repositorySiswa: RepositorySiswa
}

class DefaultContainerApp : ContainerApp {
    override val repositorySiswa: RepositorySiswa by lazy { FirebaseRepositorySiswa() }
}

class AplikasiDataSiswa : Application() {
    val container: ContainerApp by lazy { DefaultContainerApp() }
}
