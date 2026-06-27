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
    }
}

rootProject.name = "GravityShiftEscapeLab"

include(":app")
include(":core")
include(":gameplay")
include(":ui")
include(":audio")
include(":effects")
include(":data")
include(":save")
include(":ads")
include(":analytics")
include(":cloud")
include(":store")
include(":events")
include(":missions")
include(":characters")
include(":levels")
