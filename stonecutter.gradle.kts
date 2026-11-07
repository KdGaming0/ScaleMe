plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.2.+" apply false
}

// Keep this in sync with `vcsVersion` in settings.gradle.kts
stonecutter active "26.3"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    replacements {
        string(current.parsed >= "1.21") {
            // In AvatarRendererMixin and EntityRendererMixin: renderNameTag gained a float parameter in 1.21
            replace(
                "Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
                "Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V"
            )
        }
        string(current.parsed < "26.2") {
            // In the hand mixins: ItemInHandRenderer's render methods became submit... in 26.2
            replace("submitArmWithItem", "renderArmWithItem")
            replace("submitHandsWithItems", "renderHandsWithItems")
        }
        string(current.parsed < "26.1") {
            // CameraRenderState moved into the .state.level package in 26.1
            replace(
                "net.minecraft.client.renderer.state.level.CameraRenderState",
                "net.minecraft.client.renderer.state.CameraRenderState"
            )
            replace(
                "net/minecraft/client/renderer/state/level/CameraRenderState",
                "net/minecraft/client/renderer/state/CameraRenderState"
            )
        }
    }
}

val releaseVersions = listOf("1.20.1", "1.21.1", "1.21.10", "1.21.11", "26.1", "26.2", "26.3")

stonecutter tasks {
    order("publishMods")
}

tasks.register("publishToAllPlatforms") {
    group       = "publishing"
    description = "Publish all release groups to Modrinth and CurseForge sequentially."
    dependsOn(releaseVersions.map { ":$it:publishMods" })
}

gradle.projectsEvaluated {
    releaseVersions.zipWithNext().forEach { (prev, next) ->
        project(":$next").tasks.matching { it.name == "publishMods" }.configureEach {
            mustRunAfter(project(":$prev").tasks.matching { it.name == "publishMods" })
        }
    }
}