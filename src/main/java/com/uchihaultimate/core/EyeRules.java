package com.uchihaultimate.core;

import com.uchihaultimate.eyes.Eye;
import com.uchihaultimate.eyes.EyeSide;
import com.uchihaultimate.eyes.EyeType;
import net.minecraft.util.RandomSource;

/**
 * Regras PURAS (sem Minecraft) sobre {@link EyeData}: sorteio, Eterno, Rinne Sharingan, cura da cegueira.
 * Separadas da logica de servidor para ficarem simples de auditar e de testar.
 */
public final class EyeRules {
    private EyeRules() {}

    /** Sorteio do primeiro despertar: exatamente 20% para cada um dos cinco (indice uniforme em 0..4). */
    public static String draw(RandomSource random) {
        return Owners.LOTTERY.get(random.nextInt(Owners.LOTTERY.size()));
    }

    /**
     * Registra o resultado do primeiro despertar. NUNCA sobrescreve um resultado ja registrado.
     * @return o resultado vigente (o novo, se acabou de sortear; o antigo, se ja existia)
     */
    public static String ensureAwakened(EyeData data, RandomSource random) {
        if (data.awakened && !data.awakenedOwner.isEmpty()) return data.awakenedOwner;
        String result = draw(random);
        data.awakened = true;
        data.awakenedOwner = result;
        data.record(Owners.H_SHARINGAN);
        data.record(Owners.historyMangekyou(result));
        return result;
    }

    /** Os dois olhos sao Mangekyou do Itachi? (Sasuke NAO e exigido.) */
    public static boolean bothItachi(EyeData data) {
        return isItachiMangekyou(data.left) && isItachiMangekyou(data.right);
    }

    private static boolean isItachiMangekyou(Eye eye) {
        return EyeData.isMangekyouEye(eye) && Owners.ITACHI.equals(eye.owner);
    }

    /**
     * Mangekyou Eterno: desbloqueia com os dois olhos Mangekyou do Itachi e evolui TODOS os Mangekyous atuais para
     * Eterno (o dono e preservado). Depois de desbloqueado, todo Mangekyou futuro tambem e Eterno ({@link #adapt}).
     * @return true se ALGO mudou (desbloqueou agora ou converteu algum olho)
     */
    public static boolean applyEternal(EyeData data) {
        boolean changed = false;
        if (!data.eternalUnlocked && bothItachi(data)) {
            data.eternalUnlocked = true;
            changed = true;
        }
        if (data.eternalUnlocked) {
            for (EyeSide side : EyeSide.values()) {
                Eye eye = data.get(side);
                if (eye.type == EyeType.MANGEKYO) {
                    data.set(side, new Eye(EyeType.ETERNAL, eye.owner));
                    changed = true;
                }
            }
        }
        return changed;
    }

    /** Olho que realmente entra ao instalar: com o Eterno desbloqueado, todo Mangekyou vira Eterno. */
    public static Eye adapt(EyeData data, Eye incoming) {
        if (data.eternalUnlocked && incoming.type == EyeType.MANGEKYO) return new Eye(EyeType.ETERNAL, incoming.owner);
        return incoming;
    }

    /** Rinne Sharingan: libera quando os cinco Mangekyous e o Rinnegan estao no historico (Byakugan NAO e exigido). */
    public static boolean applyRinne(EyeData data) {
        if (data.rinneUnlocked || !data.rinneRequirementsMet()) return false;
        data.rinneUnlocked = true;
        data.activeEye = "rinne";
        return true;
    }

    /** Instalar qualquer Sharingan (comum, os cinco Mangekyous ou Eterno) devolve a visao. */
    public static boolean cures(Eye incoming) {
        return EyeData.isSharinganFamily(incoming);
    }

    /** Cura a cegueira. @return true se havia cegueira. */
    public static boolean cureBlindness(EyeData data) {
        if (data.blindMask == 0) return false;
        data.blindMask = 0;
        return true;
    }

    /**
     * Olho "ativo" (define o Susanoo do personagem): o preferido do jogador se ainda for valido, senao o do olho
     * esquerdo, senao o do direito, senao o Rinne Sharingan (se liberado). Vazio = nenhum.
     */
    public static String resolveActive(EyeData data) {
        java.util.List<String> owners = data.installedOwners();
        String want = data.activeEye;
        if (!want.isEmpty()) {
            if ("rinne".equals(want) && data.rinneUnlocked) return "rinne";
            if (owners.contains(want)) return want;
        }
        if (!owners.isEmpty()) return owners.get(0);
        return data.rinneUnlocked ? "rinne" : "";
    }
}
