package app.revanced.patches.tiktok.misc.share

import app.revanced.patcher.extensions.replaceInstruction
import app.revanced.patcher.patch.PatchException
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.tiktok.misc.extension.sharedExtensionPatch
import app.revanced.util.forEachInstructionAsSequence
import app.revanced.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SANITIZER = "Lapp/revanced/extension/tiktok/share/ShareUrlSanitizer;"

@Suppress("unused")
val sanitizeSharingLinksPatch = bytecodePatch(
    name = "Sanitize sharing links",
    description = "Removes tracking parameters from TikTok links copied or shared as text.",
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith("com.ss.android.ugc.trill", "com.zhiliaoapp.musically")

    apply {
        var clipboard = 0
        var shares = 0
        // Keep the original argument registers and return type. Do not rewrite the
        // extension's own calls or unrelated Intent extras.
        forEachInstructionAsSequence(
            match = match@{ owner, method, instruction, index ->
                if (instruction !is Instruction35c) return@match null
                val ref = instruction.getReference<MethodReference>() ?: return@match null
                if (ref.name != "newPlainText" && ref.name != "putExtra") return@match null
                if (owner.type.startsWith("Lapp/revanced/")) return@match null
                val args = ref.parameterTypes.joinToString("")
                val c = instruction.registerC
                val d = instruction.registerD
                when {
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                        ref.definingClass == "Landroid/content/ClipData;" && ref.name == "newPlainText" &&
                        args == "Ljava/lang/CharSequence;Ljava/lang/CharSequence;" -> {
                        clipboard++
                        index to "invoke-static {v$c, v$d}, $SANITIZER->newPlainText($args)Landroid/content/ClipData;"
                    }
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        ref.definingClass == "Landroid/content/Intent;" && ref.name == "putExtra" &&
                        (args == "Ljava/lang/String;Ljava/lang/String;" ||
                            args == "Ljava/lang/String;Ljava/lang/CharSequence;") &&
                        method.implementation?.instructions?.any {
                            it.getReference<StringReference>()?.string == "android.intent.extra.TEXT"
                        } == true -> {
                        shares++
                        index to "invoke-static {v$c, v$d, v${instruction.registerE}}, $SANITIZER->putExtra(Landroid/content/Intent;$args)Landroid/content/Intent;"
                    }
                    else -> null
                }
            },
            transform = { method, change -> method.replaceInstruction(change.first, change.second) },
        )
        println("TikTok share hooks: $clipboard clipboard, $shares text extras")
        if (clipboard == 0 || shares == 0) throw PatchException("Missing Android share or clipboard calls")
    }
}
