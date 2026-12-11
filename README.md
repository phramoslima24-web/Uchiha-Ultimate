# Uchiha Ultimate — Narutoto 0.4.1 (Forge 1.20.1)

Addon independente: sistema central de olhos + Mangekyou. **Substitui** o addon Mangekyou e a parte de olhos do addon Extração de Olhos (não use junto com `narutoto_mangekyou` nem com o `edotensei` antigo, pois compartilham mecânicas). Requer Narutoto 0.4.1+, Forge 47.x e GeckoLib 4.x.

## Funcionalidades
- **Olhos independentes** (esquerdo/direito): tipo + dono. Extração em cadáveres (SHIFT + botão direito), retirada (P / SHIFT+P), transplante (botão direito com o olho).
- **Sorteio do primeiro despertar:** Madara, Itachi, Shisui, Sasuke, Obito — exatamente 20% cada (`nextInt(5)`), permanente (nunca sorteia de novo, nem após morte/relog/reinício).
- **Olhos mistos:** cada olho mantém os poderes do seu dono; poderes presos a um lado (Rewind = esquerdo, Time Stop = direito, Izanagi/Izanami por olho) valem pelo olho daquele lado.
- **Mangekyou Eterno:** desbloqueia com os dois olhos Mangekyou do Itachi (Sasuke não é exigido); todos os Mangekyous atuais viram Eternos e os futuros também; a forma do Narutoto sobe para 3 (funcional).
- **Rinne Sharingan:** liberado pelo histórico permanente (5 Mangekyous + Rinnegan; Byakugan não exigido).
- **Izanagi/Izanami:** qualquer Sharingan (comum ou os cinco Mangekyous) devolve a visão; o olho de origem não é exigido. O Eterno não cega.
- **Drops duplicados do Narutoto** (olho do Itachi, do Sasuke e dos Uchiha comuns) são removidos; os olhos vêm da extração.
- Habilidades originais do addon Mangekyou preservadas (Susanoo, Amaterasu, Tsukuyomi, Kotoamatsukami, Rewind, Time Stop, Izanagi, Izanami, Rinne, Kamui do Obito...).
- `/olhos status|definir` (permissão 2). API: veja `docs/API.md`.

## Origem dos olhos
Narutoto 0.4.1 não tem NPC de Madara, Shisui nem Obito. Esses Mangekyous vêm do sorteio, da aba criativa "Uchiha Ultimate" e de transplantes; cadáveres deles podem ser registrados por outros addons via API.

## Compilar (GitHub Actions)
Suba esta pasta num repositório e rode **Actions → build-jar** (também roda em push na `main`). O JAR sai como artefato `uchiha-ultimate-jar`. O build **não** usa nenhum arquivo local: Forge e GeckoLib vêm de Maven público e o Narutoto é acessado só por reflexão.
