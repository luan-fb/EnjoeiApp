pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    // PREFER_SETTINGS em vez de FAIL_ON_PROJECT_REPOS por causa do módulo
    // Flutter: o `flutter-gradle-plugin` declara o repositório dos artefatos
    // do engine no próprio projeto, o que FAIL_ON_PROJECT_REPOS trata como
    // erro. Com PREFER_SETTINGS a declaração do plugin é ignorada e vale a
    // daqui — mantendo a resolução centralizada, que era o objetivo original.
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        // Artefatos do engine do Flutter (flutter_embedding, libflutter).
        maven { url = uri("https://storage.googleapis.com/download.flutter.io") }
    }
}

rootProject.name = "EnjoeiApp"
include(":app")

// Inclui o módulo Flutter no build do host.
//
// O `include_flutter.groovy` é gerado por `flutter pub get` dentro de
// `enjoei_flutter/.android/`. Ele registra o projeto `:flutter` e carrega o
// plugin Gradle que vem com o SDK do Flutter, lendo o caminho do SDK de
// `.android/local.properties` — por isso `flutter pub get` precisa ter rodado
// no módulo antes do primeiro build.
//
// Aqui o caminho é relativo dentro do próprio repositório. Num arranjo em que
// o módulo Flutter vivesse em outro repo, este seria o ponto de acoplamento —
// resolvido por submodule, path local combinado entre os devs, ou publicando
// o módulo como AAR versionado.
apply(from = File(settingsDir, "enjoei_flutter/.android/include_flutter.groovy"))
