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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // jlibtorrent (native libtorrent bindings). Mirrored under libs/m2 because
        // dl.frostwire.com is blocked on some networks; the mirror is populated by
        // libs/fetch-jlibtorrent.sh from the GitHub release AAR.
        maven(url = uri("${rootDir}/libs/m2")) {
            content { includeGroup("com.frostwire") }
        }
        maven("https://dl.frostwire.com/maven") {
            content { includeGroup("com.frostwire") }
        }
    }
}
rootProject.name = "DualNet"
include(":app")
