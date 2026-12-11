package br.com.uchihaultimate.kamui;

import net.mcreator.narutoto.network.NarutotoModVariables.PlayerVariables;

/**
 * Regras do Kamui usadas pelos mixins nos procedimentos ORIGINAIS do Narutoto (nada foi reescrito). O original so deixa
 * usar o Kamui na forma 2 do Sharingan e, no clique do Kamui, exige o dono "obito". Aqui qualquer Mangekyou ativo
 * (forma 2, Eterno ou Rinnegan), de qualquer dono (Madara, Itachi, Shisui, Sasuke ou Obito), conta como apto.
 * Os mixins so alteram o que o procedimento LE; o valor salvo do jogador nunca e modificado, entao olhos mistos e os
 * poderes de cada Mangekyou nao se sobrescrevem.
 */
public final class KamuiRules {
    private KamuiRules() {}

    /** Forma do Sharingan vista pelo Kamui: 2 para qualquer forma Mangekyou ou maior; as demais ficam como estao. */
    public static double kamuiForm(PlayerVariables vars) {
        double form = vars.if_sharigan;
        return form >= 2.0D ? 2.0D : form;
    }

    /** Dono do Mangekyou visto pelo Kamui: "obito" sempre que o Mangekyou esta ativo. */
    public static String kamuiOwner(PlayerVariables vars) {
        return vars.if_sharigan >= 2.0D ? "obito" : vars.mangekyo_owner;
    }
}
