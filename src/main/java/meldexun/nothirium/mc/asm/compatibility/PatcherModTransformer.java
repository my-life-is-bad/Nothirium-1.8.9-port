package meldexun.nothirium.mc.asm.compatibility;

import meldexun.asmutil2.ASMUtil;
import meldexun.asmutil2.IClassTransformerRegistry;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public class PatcherModTransformer {
    public static void registerTransformers(IClassTransformerRegistry registry) {
        /*
        This transformer adds basically this code snippet to SectionRenderCache's calculateCombinedLight method :

        if (PatcherConfig.fullbright) {
            return LightUtil.pack(15, 15);
         }

        */

        registry.add("meldexun.nothirium.mc.renderer.chunk.SectionRenderCache", "calculateCombinedLight", "(Lnet/minecraft/util/BlockPos;I)I", 2, (methodNode) -> {
            AbstractInsnNode targetNode = methodNode.instructions.getFirst();

            FieldInsnNode flagNode = new FieldInsnNode(Opcodes.GETSTATIC, "club/sk1er/patcher/config/PatcherConfig", "fullbright", "Z");

            LabelNode endIfLabel = new LabelNode();

            methodNode.instructions.insertBefore(targetNode, ASMUtil.listOf(
                    flagNode,
                    new JumpInsnNode(Opcodes.IFEQ, endIfLabel),
                    new IntInsnNode(Opcodes.BIPUSH, 15),
                    new IntInsnNode(Opcodes.BIPUSH, 15),
                    new MethodInsnNode(Opcodes.INVOKESTATIC, "meldexun/nothirium/mc/util/LightUtil", "pack", "(II)I", false),
//                    new IntInsnNode(Opcodes.ISTORE, 3),
                    new InsnNode(Opcodes.IRETURN),
                    endIfLabel
            ));
        });
    }
}
