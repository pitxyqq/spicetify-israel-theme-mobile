package app.israel.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch

/** The same Spotify build that the Spicetify patches for Android target. */
private val spotify = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APKM,
    targets = listOf(
        AppTarget(version = "9.2.4.2644", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 148916300)),
    ),
)

@Suppress("unused")
val israelCinemaPatch = bytecodePatch(
    name = "Israel Cinema",
    description = "Adds the turning Star of David, artwork backdrop, bass-synced cinematic effects and the " +
        "Israel Hub. Use it with the Theme colors patch and an Israel Mobile theme. Requires Android 11 or later.",
    default = true,
) {
    compatibleWith(spotify)
    extendWith("extensions/israel-cinema.dex")

    execute {
        val onCreate = mutableClassDefBy("Lcom/spotify/music/SpotifyMainActivity;").methods.firstOrNull { method ->
            method.name == "onCreate" && method.implementation != null &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("SpotifyMainActivity.onCreate wasn't found. Use Spotify 9.2.4.2644.")

        onCreate.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/israel/cinema/IsraelCinema;->install(Landroid/app/Activity;)V",
        )
    }
}
