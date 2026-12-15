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
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "enois"

include(":app")
include(":core:common")
include(":core:theme")
include(":core:network")
include(":core:ui")
include(":core:database")
include(":core:datastore")
include(":core:crypto")
include(":core:push")
include(":core:sse")
include(":feature:auth")
include(":feature:feed")
include(":feature:profile")
include(":feature:notifications")
include(":feature:search")
include(":feature:messages")
include(":feature:communities")
include(":feature:groups")
include(":feature:events")
include(":feature:blog")
include(":feature:jobs")
include(":feature:settings")
include(":feature:calls")
include(":feature:calendar")
include(":feature:games")
include(":feature:social")
include(":feature:moderation")
include(":feature:legal")
