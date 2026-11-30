package app.syncit.patches.sync.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.syncit.patches.sync.Constants.SYNC_FOR_REDDIT
import app.syncit.patches.sync.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/syncit/extension/HideListFlairPatch;"

@Suppress("unused")
val hideListFlairPatch = patch(
    name = "Hide flair in the list",
    description = "Hides the flair and awards chips under each post in the list layout. Compact " +
            "and smaller card layouts keep theirs."
) {
    compatibleWith(SYNC_FOR_REDDIT)

    dependsOn(sharedExtensionPatch)

    execute {
        val method = compactHolderFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        val extraIndex = instructions.indexOfFirst { instruction ->
            instruction.getReference<FieldReference>()?.definingClass ==
                    "Lcom/laurencedawson/reddit_sync/ui/viewholders/posts/compact/CompactHolder;" &&
                    instruction.getReference<FieldReference>()?.name == "mExtraWrapper"
        }
        check(extraIndex >= 0) { "Could not find the flair row." }

        val hideIndex = (extraIndex + 1 until instructions.size).firstOrNull { index ->
            val reference = instructions[index].getReference<MethodReference>()
            reference?.definingClass == "Landroid/view/ViewGroup;" &&
                    reference.name == "setVisibility" &&
                    reference.parameterTypes == listOf("I")
        } ?: error("Could not find where the flair row is shown.")

        method.addInstructions(
            hideIndex + 1,
            """
                invoke-virtual {p0}, Ltb/a;->m()I
                move-result v0
                iget-object p1, p0, Lcom/laurencedawson/reddit_sync/ui/viewholders/posts/compact/CompactHolder;->mExtraWrapper:Landroid/view/ViewGroup;
                invoke-static {v0, p1}, $EXTENSION_CLASS_DESCRIPTOR->hideForList(ILandroid/view/ViewGroup;)V
            """
        )
    }
}
