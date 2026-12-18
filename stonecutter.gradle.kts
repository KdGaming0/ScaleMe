plugins {
    id("me.modmuss50.mod-publish-plugin") version "2.2.+" apply false
    id("net.neoforged.moddev") version "2.0.151" apply false
}

// Keep this in sync with `vcsVersion` in settings.gradle.kts
stonecutter active "26.4"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    // The loader, from the project name ("26.3-neoforge"), for `//? if neoforge` and `//? if fabric`
    constants.match(if (current.project.endsWith("-neoforge")) "neoforge" else "fabric", "fabric", "neoforge")

    replacements {
        string(current.parsed >= "1.21") {
            // In AvatarRendererMixin and EntityRendererMixin: renderNameTag gained a float parameter in 1.21
            replace(
                "Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
                "Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V"
            )
            include("**/mixin/AvatarRendererMixin.java", "**/mixin/EntityRendererMixin.java")
        }
        string(current.parsed < "26.4") {
            // Mth.clamp was removed in 26.4 in favour of Math.clamp (Java 21+; 1.20.1 compiles on Java 17).
            replace("Math.clamp(", "Mth.clamp(")
        }
        string(current.parsed < "26.2") {
            // ItemInHandRenderer's render methods became submit... in 26.2. ItemInHandLayer kept its name, so only these files.
            replace("submitArmWithItem", "renderArmWithItem")
            replace("submitHandsWithItems", "renderHandsWithItems")
            include("**/mixin/FirstPersonHandsAndItemsMixin.java", "**/mixin/FirstPersonHandsAndItemsRendererMixin.java")
        }
        regex(current.parsed < "26.1") {
            // GUI drawing was renamed render -> extract in 26.1. \b keeps GuiGraphicsExtractorMixin intact.
            replace("\\bGuiGraphicsExtractor\\b", "GuiGraphics", "\\bGuiGraphics\\b", "GuiGraphicsExtractor")
        }
        string(current.parsed < "26.1") {
            replace("void extractRenderState(", "void render(")
            replace("super.extractRenderState(", "super.render(")
            replace("extractWidgetRenderState(", "renderWidget(")
            replace("extractContents(", "renderContents(")
            replace("extractDefaultSprite(", "renderDefaultSprite(")
            replace("extractBackground(", "renderBackground(")
            replace("graphics.text(", "graphics.drawString(")
            replace("graphics.centeredText(", "graphics.drawCenteredString(")
            replace("graphics.fakeItem(", "graphics.renderFakeItem(")
            replace("graphics.entity(", "graphics.submitEntityRenderState(")
        }
        regex(current.parsed < "1.21.11") {
            replace("\\bIdentifier\\b", "ResourceLocation", "\\bResourceLocation\\b", "Identifier")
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

val releaseVersions = listOf(
    "1.20.1", "1.21.1", "1.21.10", "1.21.11", "26.1", "26.2", "26.3", "26.4",
    "26.1-neoforge", "26.2-neoforge", "26.3-neoforge", "26.4-neoforge",
)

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
        val prevPublish = project(":$prev").tasks.matching { it.name == "publishMods" }
        project(":$next").tasks.matching { it.name.startsWith("publish") }.configureEach {
            mustRunAfter(prevPublish)
        }
    }
}