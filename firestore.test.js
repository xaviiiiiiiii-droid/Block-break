const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write user stats or level progress", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("level_progress").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        displayName: "Hacker",
        bestEndlessScore: 999,
        totalGamesPlayed: 1,
        totalLinesCleared: 10,
        highestUnlockedLevel: 1,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated owner can create and update PlayerStats matching Kotlin repository payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alicia",
      bestEndlessScore: 0,
      totalGamesPlayed: 0,
      totalLinesCleared: 0,
      highestUnlockedLevel: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update: displayName
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alicia Pro",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: endless score & stats
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bestEndlessScore: 420,
      totalGamesPlayed: 1,
      totalLinesCleared: 5,
      highestUnlockedLevel: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bestEndlessScore: 999,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bestEndlessScore: 500,
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future tampered timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bestEndlessScore: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner can create, list, and update LevelProgress without @DocumentId id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list must succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("level_progress").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("level_progress")
      .doc("level_1")
      .set({
        levelNumber: 1,
        completed: true,
        bestScore: 280,
        stars: 2,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("level_progress")
      .doc("level_1")
      .update({
        completed: true,
        bestScore: 510,
        stars: 3,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject invalid stars (> 3) and redundant id field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("level_progress")
      .doc("level_2")
      .set({
        id: "level_2",
        levelNumber: 2,
        completed: true,
        bestScore: 300,
        stars: 4,
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Cross-user isolation blocks reading or modifying another user's stats and levels", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      bestEndlessScore: 1000,
      totalGamesPlayed: 3,
      totalLinesCleared: 14,
      highestUnlockedLevel: 4,
      createdAt: created,
      updatedAt: created,
    });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("level_progress")
      .doc("level_1")
      .set({
        levelNumber: 1,
        completed: true,
        bestScore: 400,
        stars: 3,
        createdAt: created,
        updatedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      bestEndlessScore: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("level_progress").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("level_progress")
      .doc("level_1")
      .get()
  );
});

test("Root admin with verified email can manage admin_emails and game_config, while spoofed unverified email is denied", async () => {
  const ROOT_UID = "root_admin_uid";
  const SPOOF_UID = "spoof_uid";
  const NEW_ADMIN_EMAIL = "segundo.admin@gmail.com";
  const created = new Date(Date.now() - 5000);

  // Spoofed unverified root email must be rejected everywhere admin rights are required
  const spoofDb = testEnv
    .authenticatedContext(SPOOF_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: false,
    })
    .firestore();

  await assertFails(
    spoofDb.collection("admin_emails").doc(NEW_ADMIN_EMAIL).set({
      email: NEW_ADMIN_EMAIL,
      addedBy: SPOOF_UID,
      createdAt: created,
    })
  );
  await assertFails(spoofDb.collection("admin_emails").get());
  await assertFails(
    spoofDb.collection("game_config").doc("global").set({
      defaultMultiplier: 10,
      unlockAllLevels: true,
      updatedBy: SPOOF_UID,
      updatedAt: created,
    })
  );

  // Verified root admin succeeds
  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "Xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("admin_emails").doc(NEW_ADMIN_EMAIL).set({
      email: NEW_ADMIN_EMAIL,
      addedBy: ROOT_UID,
      createdAt: created,
    })
  );
  await assertSucceeds(rootDb.collection("admin_emails").get());

  // Root admin cannot delete the root admin entry itself
  await assertFails(
    rootDb.collection("admin_emails").doc("xavicharro3000@gmail.com").delete()
  );

  // Root admin can create & update game_config/global
  await assertSucceeds(
    rootDb.collection("game_config").doc("global").set({
      defaultMultiplier: 5,
      unlockAllLevels: true,
      updatedBy: ROOT_UID,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    rootDb.collection("game_config").doc("global").update({
      defaultMultiplier: 10,
      unlockAllLevels: false,
      updatedBy: ROOT_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    rootDb.collection("game_config").doc("global").update({
      hiddenSkinIds: ["neon", "lava"],
      updatedBy: ROOT_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Dynamically added admin Gmail gets admin access, while regular user cannot list or write admin docs", async () => {
  const ROOT_UID = "root_admin_uid";
  const SECOND_UID = "second_admin_uid";
  const REGULAR_UID = "regular_user_uid";
  const SECOND_EMAIL = "ayudante@gmail.com";
  const REGULAR_EMAIL = "jugador@gmail.com";
  const created = new Date(Date.now() - 5000);

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("admin_emails").doc(SECOND_EMAIL).set({
      email: SECOND_EMAIL,
      addedBy: ROOT_UID,
      createdAt: created,
    })
  );

  const secondAdminDb = testEnv
    .authenticatedContext(SECOND_UID, {
      email: SECOND_EMAIL,
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(secondAdminDb.collection("admin_emails").doc(SECOND_EMAIL).get());
  await assertSucceeds(secondAdminDb.collection("admin_emails").get());
  await assertSucceeds(
    secondAdminDb.collection("game_config").doc("global").set({
      defaultMultiplier: 3,
      unlockAllLevels: true,
      updatedBy: SECOND_UID,
      updatedAt: created,
    })
  );

  // Regular user can check only their own email doc and read game_config/global
  const regularDb = testEnv
    .authenticatedContext(REGULAR_UID, {
      email: REGULAR_EMAIL,
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(regularDb.collection("admin_emails").doc(REGULAR_EMAIL).get());
  await assertSucceeds(regularDb.collection("game_config").doc("global").get());

  // Regular user cannot read other admin doc, list admin_emails, or mutate admin collections
  await assertFails(regularDb.collection("admin_emails").doc(SECOND_EMAIL).get());
  await assertFails(regularDb.collection("admin_emails").get());
  await assertFails(
    regularDb.collection("admin_emails").doc(REGULAR_EMAIL).set({
      email: REGULAR_EMAIL,
      addedBy: REGULAR_UID,
      createdAt: created,
    })
  );
  await assertFails(regularDb.collection("admin_emails").doc(SECOND_EMAIL).delete());
  await assertFails(
    regularDb.collection("game_config").doc("global").update({
      defaultMultiplier: 50,
      unlockAllLevels: true,
      updatedBy: REGULAR_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("World leaderboard allows signed-in filtered reads and owner writes, while blocking unauthenticated, cross-user, and tampered payloads", async () => {
  const created = new Date(Date.now() - 5000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("world_leaderboard").where("published", "==", true).get());
  await assertFails(unauthDb.collection("world_leaderboard").doc(ALICE_UID).get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("world_leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alicia",
      published: true,
      bestEndlessScore: 1200,
      bestLineClear: 3,
      bestMatchLines: 22,
      bestCombo: 5,
      totalLinesCleared: 80,
      totalGamesPlayed: 4,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("world_leaderboard").doc(ALICE_UID).update({
      bestEndlessScore: 1500,
      cheatFlag: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject setting published: false
  await assertFails(
    aliceDb.collection("world_leaderboard").doc(ALICE_UID).update({
      published: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid update succeeds
  await assertSucceeds(
    aliceDb.collection("world_leaderboard").doc(ALICE_UID).update({
      displayName: "Alicia Pro",
      published: true,
      bestEndlessScore: 1650,
      bestLineClear: 4,
      bestMatchLines: 30,
      bestCombo: 7,
      totalLinesCleared: 110,
      totalGamesPlayed: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can query published world leaderboard and read Alice's entry, but cannot modify or delete it
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("world_leaderboard").where("published", "==", true).get());
  await assertSucceeds(bobDb.collection("world_leaderboard").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("world_leaderboard").get()); // unfiltered list rejected
  await assertFails(
    bobDb.collection("world_leaderboard").doc(ALICE_UID).update({
      bestEndlessScore: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("world_leaderboard").doc(ALICE_UID).delete());
});

test("PlayerWallet enforces owner-only access, valid schema, and rejects cross-user or shadow updates", async () => {
  const created = new Date(Date.now() - 5000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").get()
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").set({
      coins: 120,
      ownedSkinIds: ["classic"],
      equippedSkinId: "classic",
      chestsOpened: 1,
      minigamesPlayed: 2,
      bestBlitzScore: 340,
      bestComboModeScore: 180,
      gemRushWins: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid update (buy skin, unlock achievement badge, update boss stats & coins)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").update({
      coins: 40,
      ownedSkinIds: ["classic", "neon"],
      equippedSkinId: "neon",
      unlockedAchievementIds: ["ach_first_game", "ach_boss_1"],
      equippedBadgeId: "ach_boss_1",
      bossesDefeated: 2,
      bestBossRound: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject negative coins
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").update({
      coins: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").update({
      coins: 99999,
      vipBypass: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").update({
      coins: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Custom skins allow admin upload/delete and signed-in active query, while blocking non-admin writes", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";
  const skinId = "custom_1734300000000";

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("custom_skins").doc(skinId).set({
      skinId,
      name: "Mi Foto Favorita",
      priceCoins: 100,
      active: true,
      limitedTime: true,
      expiresAtMillis: Date.now() + 86400000,
      packMode: false,
      imageBase64s: ["ABCDEFGHIJ1234567890"],
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Signed-in regular user can query active custom skins, but cannot create, update, or delete
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("custom_skins").where("active", "==", true).get());
  await assertFails(bobDb.collection("custom_skins").get());
  await assertFails(
    bobDb.collection("custom_skins").doc("bob_skin_1").set({
      skinId: "bob_skin_1",
      name: "Fake Skin",
      priceCoins: 0,
      active: true,
      limitedTime: false,
      expiresAtMillis: 0,
      packMode: false,
      imageBase64s: ["ABCDEFGHIJ1234567890"],
      createdBy: BOB_UID,
      createdAt: created,
    })
  );
  await assertFails(bobDb.collection("custom_skins").doc(skinId).delete());

  // Unauthenticated blocked
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("custom_skins").where("active", "==", true).get());

  // Admin can delete
  await assertSucceeds(rootDb.collection("custom_skins").doc(skinId).delete());
});

test("Seasonal event config and custom backgrounds allow admin management and signed-in reads while blocking non-admins", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";
  const bgId = "bg_custom_1734300000000";

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("game_config").doc("global").set({
      defaultMultiplier: 2,
      unlockAllLevels: false,
      hiddenBackgroundIds: ["bg_obsidian"],
      eventName: "Lluvia de cofres x2",
      coinMultiplier: 2,
      chestDenominator: 5,
      eventScoreMultiplier: 2,
      updatedBy: ROOT_UID,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    rootDb.collection("custom_backgrounds").doc(bgId).set({
      backgroundId: bgId,
      name: "Fondo Galáctico",
      priceCoins: 150,
      active: true,
      limitedTime: true,
      expiresAtMillis: Date.now() + 86400000,
      imageBase64: "ABCDEFGHIJ1234567890",
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("custom_backgrounds").where("active", "==", true).get());
  await assertFails(bobDb.collection("custom_backgrounds").get());
  await assertFails(bobDb.collection("custom_backgrounds").doc(bgId).delete());
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("wallet").doc("main").set({
      coins: 500,
      ownedSkinIds: ["classic"],
      equippedSkinId: "classic",
      ownedEffectIds: ["fx_classic", "fx_laser"],
      equippedEffectId: "fx_laser",
      ownedTrailIds: ["trail_none", "trail_neon"],
      equippedTrailId: "trail_neon",
      ownedBackgroundIds: ["bg_classic", bgId],
      equippedBackgroundId: bgId,
      chestsOpened: 2,
      minigamesPlayed: 1,
      bestBlitzScore: 0,
      bestComboModeScore: 0,
      gemRushWins: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(rootDb.collection("custom_backgrounds").doc(bgId).delete());
});

test("Admin gifted_chests can be created by admin, queried and claimed by verified recipient Gmail, and blocked for others", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";
  const chestId = "gift_1734400000000";
  const aliceEmail = "alice.player@gmail.com";
  const bobEmail = "bob.other@gmail.com";

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("gifted_chests").doc(chestId).set({
      chestId,
      recipientEmail: aliceEmail,
      tier: "JACKPOT",
      coins: 500,
      skinId: "diamond_royale",
      effectId: "fx_supernova",
      trailId: "trail_galaxy",
      backgroundId: "",
      unlockedSummary: "Skin: Diamante Real · Explosión: Supernova",
      note: "¡Disfruta este cofre!",
      sentByEmail: "xavicharro3000@gmail.com",
      createdAt: created,
    })
  );

  // Regular user cannot create gifted chests
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "Alice.Player@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertFails(
    aliceDb.collection("gifted_chests").doc("hack_chest").set({
      chestId: "hack_chest",
      recipientEmail: aliceEmail,
      tier: "JACKPOT",
      coins: 99999,
      skinId: "",
      effectId: "",
      trailId: "",
      backgroundId: "",
      unlockedSummary: "",
      note: "",
      sentByEmail: aliceEmail,
      createdAt: created,
    })
  );

  // Alice can query her own gifted chests by lowercase email
  await assertSucceeds(
    aliceDb.collection("gifted_chests").where("recipientEmail", "==", aliceEmail).get()
  );

  // Bob cannot query unfiltered or read/delete Alice's chest
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: bobEmail,
      email_verified: true,
    })
    .firestore();
  await assertFails(bobDb.collection("gifted_chests").where("recipientEmail", "==", aliceEmail).get());
  await assertFails(bobDb.collection("gifted_chests").doc(chestId).get());
  await assertFails(bobDb.collection("gifted_chests").doc(chestId).delete());

  // Alice can delete (claim) her chest after crediting wallet
  await assertSucceeds(aliceDb.collection("gifted_chests").doc(chestId).delete());
});

test("GameConfig announcement/balance tuning and PlayerWallet new minigame scores & league rewards validate cleanly", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("game_config").doc("global").set({
      defaultMultiplier: 1,
      unlockAllLevels: false,
      announcementText: "¡Torneo de Liga Mítica activo!",
      bossHpPercent: 150,
      blitzDurationSec: 90,
      updatedBy: ROOT_UID,
      updatedAt: created,
    })
  );

  // Reject out-of-range bossHpPercent or blitzDurationSec
  await assertFails(
    rootDb.collection("game_config").doc("global").update({
      bossHpPercent: 10,
      updatedBy: ROOT_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    rootDb.collection("game_config").doc("global").update({
      blitzDurationSec: 5,
      updatedBy: ROOT_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").set({
      coins: 350,
      ownedSkinIds: ["classic"],
      equippedSkinId: "classic",
      chestsOpened: 1,
      minigamesPlayed: 4,
      bestBlitzScore: 220,
      bestComboModeScore: 180,
      gemRushWins: 1,
      bestBombDefusalScore: 640,
      bestGravityScore: 510,
      bestChaosScore: 980,
      unlockedAchievementIds: ["league_bronze", "league_silver", "ach_first_game"],
      equippedBadgeId: "ach_first_game",
      bossesDefeated: 2,
      bestBossRound: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").update({
      bestBombDefusalScore: 1200,
      bestGravityScore: 900,
      bestChaosScore: 1800,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject negative minigame score
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").update({
      bestBombDefusalScore: -50,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Custom levels allow admin create/delete, signed-in active list query, wallet completion tracking, and block non-admin writes", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";
  const levelId = "lvl_1734500000000";
  const sampleTilemap = Array(64).fill(".").map((v, i) => (i === 0 ? "G2" : i === 9 ? "S" : i === 18 ? "I1" : v)).join(",");

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    rootDb.collection("custom_levels").doc(levelId).set({
      levelId,
      name: "Templo de Gemas",
      subtitle: "Destruye 6 gemas en 90s",
      mode: "GRAVITY",
      boardSize: 8,
      goalType: "GEMS",
      goalTarget: 6,
      timeLimitSec: 90,
      moveLimit: 0,
      rewardCoins: 350,
      rewardChest: true,
      rewardSkinId: "neon_cyber",
      rewardCosmeticKind: "SKIN",
      limitedTime: true,
      expiresAtMillis: Date.now() + 86400000,
      tilemapData: sampleTilemap,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("custom_levels").where("active", "==", true).get());
  await assertFails(bobDb.collection("custom_levels").get());
  await assertFails(bobDb.collection("custom_levels").doc(levelId).delete());
  await assertFails(
    bobDb.collection("custom_levels").doc("bob_lvl").set({
      levelId: "bob_lvl",
      name: "Hack Level",
      subtitle: "",
      mode: "CLASSIC",
      boardSize: 8,
      goalType: "SCORE",
      goalTarget: 100,
      timeLimitSec: 0,
      moveLimit: 0,
      rewardCoins: 50000,
      rewardChest: true,
      rewardSkinId: "",
      rewardCosmeticKind: "",
      limitedTime: false,
      expiresAtMillis: 0,
      tilemapData: sampleTilemap,
      active: true,
      createdBy: BOB_UID,
      createdAt: created,
    })
  );

  // Player records completedCustomLevelIds in wallet
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("wallet").doc("main").set({
      coins: 350,
      ownedSkinIds: ["classic", "neon_cyber"],
      equippedSkinId: "classic",
      chestsOpened: 1,
      minigamesPlayed: 0,
      bestBlitzScore: 0,
      bestComboModeScore: 0,
      gemRushWins: 0,
      completedCustomLevelIds: [levelId],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin can delete custom level
  await assertSucceeds(rootDb.collection("custom_levels").doc(levelId).delete());
});

test("Custom levels support placementCategory/unlockAfterLevel, custom_pieces enforce admin writes, and GameConfig accepts startingCombo/customPiecesEnabled", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";
  const levelId = "lvl_adv_zero";
  const pieceId = "piece_cross_x2";
  const sampleTilemap = Array(64).fill(".").join(",");

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  // Adventure level placed before level 1 (unlockAfterLevel = 0)
  await assertSucceeds(
    rootDb.collection("custom_levels").doc(levelId).set({
      levelId,
      name: "Prólogo de Aventura",
      subtitle: "Nivel 0 desbloqueado primero",
      mode: "CLASSIC",
      boardSize: 8,
      goalType: "SCORE",
      goalTarget: 250,
      timeLimitSec: 0,
      moveLimit: 0,
      rewardCoins: 200,
      rewardChest: false,
      rewardSkinId: "",
      rewardCosmeticKind: "",
      limitedTime: false,
      expiresAtMillis: 0,
      tilemapData: sampleTilemap,
      placementCategory: "ADVENTURE",
      unlockAfterLevel: 0,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Invalid placementCategory is rejected
  await assertFails(
    rootDb.collection("custom_levels").doc("lvl_bad_cat").set({
      levelId: "lvl_bad_cat",
      name: "Bad Cat",
      subtitle: "",
      mode: "CLASSIC",
      boardSize: 8,
      goalType: "SCORE",
      goalTarget: 200,
      timeLimitSec: 0,
      moveLimit: 0,
      rewardCoins: 100,
      rewardChest: false,
      rewardSkinId: "",
      rewardCosmeticKind: "",
      limitedTime: false,
      expiresAtMillis: 0,
      tilemapData: sampleTilemap,
      placementCategory: "SECRET",
      unlockAfterLevel: 0,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Admin creates custom piece
  await assertSucceeds(
    rootDb.collection("custom_pieces").doc(pieceId).set({
      pieceId,
      name: "Cruz Gigante",
      colorIndex: 4,
      scale: 2,
      rows: 6,
      cols: 6,
      cellsData: "0:2;0:3;1:2;1:3;2:0;2:1;2:2;2:3;2:4;2:5;3:0;3:1;3:2;3:3;3:4;3:5;4:2;4:3;5:2;5:3",
      includeInNormalPool: true,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Reject oversized rows (>7) or scale (>3)
  await assertFails(
    rootDb.collection("custom_pieces").doc("piece_too_big").set({
      pieceId: "piece_too_big",
      name: "Demasiado Grande",
      colorIndex: 1,
      scale: 4,
      rows: 8,
      cols: 8,
      cellsData: "0:0",
      includeInNormalPool: false,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("custom_pieces").where("active", "==", true).get());
  await assertFails(bobDb.collection("custom_pieces").get());
  await assertFails(bobDb.collection("custom_pieces").doc(pieceId).delete());
  await assertFails(
    bobDb.collection("custom_pieces").doc("bob_piece").set({
      pieceId: "bob_piece",
      name: "Hack Piece",
      colorIndex: 0,
      scale: 1,
      rows: 1,
      cols: 1,
      cellsData: "0:0",
      includeInNormalPool: true,
      active: true,
      createdBy: BOB_UID,
      createdAt: created,
    })
  );

  // Admin deletes custom piece
  await assertSucceeds(rootDb.collection("custom_pieces").doc(pieceId).delete());

  // GameConfig accepts startingCombo and customPiecesEnabled
  await assertSucceeds(
    rootDb.collection("game_config").doc("global").set({
      defaultMultiplier: 1,
      unlockAllLevels: false,
      startingCombo: 3,
      customPiecesEnabled: true,
      updatedBy: ROOT_UID,
      updatedAt: created,
    })
  );
  await assertFails(
    rootDb.collection("game_config").doc("global").update({
      startingCombo: 25,
      updatedBy: ROOT_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner-only Panel de Reglas enforces root owner writes, blocks regular admins, and isolates Global vs Personal items", async () => {
  const ROOT_UID = "root_owner_uid";
  const REGULAR_ADMIN_UID = "reg_admin_uid";
  const created = new Date(Date.now() - 5000);

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "Xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  const regAdminDb = testEnv
    .authenticatedContext(REGULAR_ADMIN_UID, {
      email: "subadmin@gmail.com",
      email_verified: true,
    })
    .firestore();

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Promote subadmin@gmail.com as a regular admin
  await assertSucceeds(
    rootDb.collection("admin_emails").doc("subadmin@gmail.com").set({
      email: "subadmin@gmail.com",
      addedBy: ROOT_UID,
      createdAt: created,
    })
  );

  const validRules = {
    personalOverrideEnabled: false,
    customGameTitle: "Block Blast Turbo",
    musicTrackId: "ARCADE_NEON",
    musicTempoPercent: 115,
    musicVolumePercent: 80,
    sfxPitchPercent: 105,
    defaultBoardSize: 9,
    traySize: 4,
    pointsPerBlock: 10,
    pointsPerLine: 50,
    emptyBoardBonus: 400,
    comboScalePercent: 150,
    keepComboOnNoClear: true,
    globalGravityEnabled: true,
    allowPieceRotation: true,
    autoRescueEnabled: false,
    maxPieceDimension: 6,
    coinsPerLine: 3,
    goldBlockChancePercent: 15,
    bombSpawnEnabled: false,
    bombSpawnIntervalMoves: 5,
    activeMapId: "",
    activeDifficultyId: "hard",
    updatedBy: ROOT_UID,
    updatedAt: created,
  };

  // Owner can write global rules & personal rules
  await assertSucceeds(rootDb.collection("game_rules").doc("global").set(validRules));
  await assertSucceeds(
    rootDb
      .collection("users")
      .doc(ROOT_UID)
      .collection("personal_rules")
      .doc("main")
      .set({ ...validRules, personalOverrideEnabled: true, musicTrackId: "BOSS_EPIC" })
  );

  // Regular admin & normal player CANNOT write global rules or personal_rules
  await assertFails(
    regAdminDb.collection("game_rules").doc("global").set({ ...validRules, updatedBy: REGULAR_ADMIN_UID })
  );
  await assertFails(
    bobDb.collection("game_rules").doc("global").set({ ...validRules, updatedBy: BOB_UID })
  );
  await assertFails(
    regAdminDb
      .collection("users")
      .doc(REGULAR_ADMIN_UID)
      .collection("personal_rules")
      .doc("main")
      .set({ ...validRules, updatedBy: REGULAR_ADMIN_UID })
  );

  // Any signed-in player can read global rules, but NOT owner's personal_rules
  await assertSucceeds(bobDb.collection("game_rules").doc("global").get());
  await assertFails(
    bobDb.collection("users").doc(ROOT_UID).collection("personal_rules").doc("main").get()
  );

  // Owner creates GLOBAL and PERSONAL custom game modes
  const baseMode = {
    name: "Modo Turbo",
    subtitle: "9x9 con gravedad y rotación",
    accentHex: "#FF3B5C",
    boardSize: 9,
    mapId: "",
    difficultyId: "normal",
    gravityEnabled: true,
    allowRotation: true,
    bombsEnabled: false,
    keepCombo: true,
    autoRescue: false,
    traySize: 4,
    timeLimitSec: 90,
    moveLimit: 0,
    targetScore: 1500,
    targetGems: 0,
    targetLines: 0,
    scoreMultiplier: 3,
    coinMultiplier: 2,
    pointsPerBlock: 10,
    pointsPerLine: 40,
    active: true,
    createdBy: ROOT_UID,
    createdAt: created,
  };

  await assertSucceeds(
    rootDb
      .collection("custom_game_modes")
      .doc("mode_global_1")
      .set({ ...baseMode, modeId: "mode_global_1", visibilityScope: "GLOBAL" })
  );
  await assertSucceeds(
    rootDb
      .collection("custom_game_modes")
      .doc("mode_personal_1")
      .set({ ...baseMode, modeId: "mode_personal_1", visibilityScope: "PERSONAL" })
  );

  // Regular admin cannot create or delete custom game modes
  await assertFails(
    regAdminDb
      .collection("custom_game_modes")
      .doc("mode_sub")
      .set({ ...baseMode, modeId: "mode_sub", visibilityScope: "GLOBAL", createdBy: REGULAR_ADMIN_UID })
  );
  await assertFails(regAdminDb.collection("custom_game_modes").doc("mode_global_1").delete());

  // Visibility isolation: Bob can list GLOBAL modes only, cannot get PERSONAL mode or list unscoped
  await assertSucceeds(
    bobDb
      .collection("custom_game_modes")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );
  await assertFails(bobDb.collection("custom_game_modes").where("active", "==", true).get());
  await assertFails(bobDb.collection("custom_game_modes").doc("mode_personal_1").get());
  // Owner can list all active modes (both GLOBAL and PERSONAL)
  await assertSucceeds(rootDb.collection("custom_game_modes").where("active", "==", true).get());

  // Owner creates custom difficulty & custom map
  await assertSucceeds(
    rootDb.collection("custom_difficulties").doc("diff_1").set({
      difficultyId: "diff_1",
      name: "Infierno",
      subtitle: "Piezas grandes y bombas rápidas",
      accentHex: "#FF4D6D",
      smartFitPercent: 35,
      scoreMultiplier: 4,
      coinMultiplier: 3,
      maxPieceDim: 7,
      startingTrashBlocks: 12,
      bombTurns: 5,
      gravityEnabled: false,
      timeLimitSec: 0,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  const map8x8 = Array(64).fill(".").join(",");
  await assertSucceeds(
    rootDb.collection("custom_maps").doc("map_1").set({
      mapId: "map_1",
      name: "Fortaleza",
      subtitle: "Muros centrales de piedra",
      boardSize: 8,
      tilemapData: map8x8,
      visibilityScope: "PERSONAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  await assertFails(bobDb.collection("custom_maps").doc("map_1").get());
  await assertSucceeds(rootDb.collection("custom_maps").doc("map_1").delete());
  await assertSucceeds(rootDb.collection("custom_difficulties").doc("diff_1").delete());
  await assertSucceeds(rootDb.collection("custom_game_modes").doc("mode_global_1").delete());
});

test("Owner-only Crear cosas collections (custom_trails, custom_effects, custom_ranks) enforce visibility and validation", async () => {
  const ROOT_UID = "owner_creator_uid";
  const REGULAR_ADMIN_UID = "regular_admin_creator_uid";
  const created = new Date(Date.now() - 1000);

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, { email: "xavicharro3000@gmail.com", email_verified: true })
    .firestore();
  const regAdminDb = testEnv
    .authenticatedContext(REGULAR_ADMIN_UID, { email: "subadmin2@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // Seed regular admin
  await assertSucceeds(
    rootDb.collection("admin_emails").doc("subadmin2@example.com").set({
      email: "subadmin2@example.com",
      addedBy: ROOT_UID,
      createdAt: created,
    })
  );

  // 1. Custom Trails
  const trailGlobal = {
    trailId: "ctrail_1",
    name: "Estela Plasma",
    description: "Energía magenta y cian al arrastrar.",
    baseStyle: "NEON",
    primaryHex: "#FF3B5C",
    secondaryHex: "#00E5FF",
    priceCoins: 180,
    exclusive: false,
    visibilityScope: "GLOBAL",
    active: true,
    createdBy: ROOT_UID,
    createdAt: created,
  };
  await assertSucceeds(rootDb.collection("custom_trails").doc("ctrail_1").set(trailGlobal));
  await assertSucceeds(
    rootDb
      .collection("custom_trails")
      .doc("ctrail_priv")
      .set({ ...trailGlobal, trailId: "ctrail_priv", visibilityScope: "PERSONAL" })
  );
  await assertFails(
    regAdminDb
      .collection("custom_trails")
      .doc("ctrail_sub")
      .set({ ...trailGlobal, trailId: "ctrail_sub", createdBy: REGULAR_ADMIN_UID })
  );
  await assertFails(unauthDb.collection("custom_trails").doc("ctrail_1").get());
  await assertSucceeds(
    bobDb
      .collection("custom_trails")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );
  await assertFails(bobDb.collection("custom_trails").doc("ctrail_priv").get());
  await assertFails(bobDb.collection("custom_trails").where("active", "==", true).get());
  await assertSucceeds(rootDb.collection("custom_trails").where("active", "==", true).get());

  // 2. Custom Effects (Explosions)
  const fxGlobal = {
    effectId: "cfx_1",
    name: "Explosión Solar",
    description: "Estallido dorado con anillos carmesí.",
    baseStyle: "SUPERNOVA",
    primaryHex: "#FFD166",
    secondaryHex: "#FF3B5C",
    priceCoins: 240,
    exclusive: false,
    visibilityScope: "GLOBAL",
    active: true,
    createdBy: ROOT_UID,
    createdAt: created,
  };
  await assertSucceeds(rootDb.collection("custom_effects").doc("cfx_1").set(fxGlobal));
  await assertSucceeds(
    rootDb
      .collection("custom_effects")
      .doc("cfx_priv")
      .set({ ...fxGlobal, effectId: "cfx_priv", visibilityScope: "PERSONAL" })
  );
  await assertFails(
    regAdminDb
      .collection("custom_effects")
      .doc("cfx_sub")
      .set({ ...fxGlobal, effectId: "cfx_sub", createdBy: REGULAR_ADMIN_UID })
  );
  await assertFails(bobDb.collection("custom_effects").doc("cfx_priv").get());
  await assertSucceeds(
    bobDb
      .collection("custom_effects")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );

  // 3. Custom Ranks
  const rankGlobal = {
    rankId: "crank_1",
    name: "Leyenda Cósmica",
    tagline: "Solo para los dioses del bloque",
    minLp: 12000,
    primaryHex: "#00F5D4",
    secondaryHex: "#9B5DE5",
    rewardCoins: 1000,
    visibilityScope: "GLOBAL",
    active: true,
    createdBy: ROOT_UID,
    createdAt: created,
  };
  await assertSucceeds(rootDb.collection("custom_ranks").doc("crank_1").set(rankGlobal));
  await assertSucceeds(
    rootDb
      .collection("custom_ranks")
      .doc("crank_priv")
      .set({ ...rankGlobal, rankId: "crank_priv", visibilityScope: "PERSONAL" })
  );
  await assertFails(
    bobDb
      .collection("custom_ranks")
      .doc("crank_hack")
      .set({ ...rankGlobal, rankId: "crank_hack", createdBy: BOB_UID })
  );
  await assertFails(bobDb.collection("custom_ranks").doc("crank_priv").get());
  await assertSucceeds(
    bobDb
      .collection("custom_ranks")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );

  // Clean deletion allowed only for root owner
  await assertFails(regAdminDb.collection("custom_trails").doc("ctrail_1").delete());
  await assertSucceeds(rootDb.collection("custom_trails").doc("ctrail_1").delete());
  await assertSucceeds(rootDb.collection("custom_effects").doc("cfx_1").delete());
  await assertSucceeds(rootDb.collection("custom_ranks").doc("crank_1").delete());
});

test("Owner-only custom_bosses enforces visibility/validation and PlayerWallet supports completedBossIds", async () => {
  const ROOT_UID = "owner_boss_uid";
  const REGULAR_ADMIN_UID = "regular_admin_boss_uid";
  const created = new Date(Date.now() - 1000);

  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, { email: "xavicharro3000@gmail.com", email_verified: true })
    .firestore();
  const regAdminDb = testEnv
    .authenticatedContext(REGULAR_ADMIN_UID, { email: "subadmin_boss@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const bossGlobal = {
    bossId: "cboss_1",
    name: "Calavera Suprema",
    subtitle: "Borra 4 bloques cada 3 turnos y 1-2 cada 25s",
    accentHex: "#FF3B5C",
    baseStyle: "SKULL",
    faceImageBase64: "",
    maxHp: 2000,
    damagePerLineBase: 58,
    attackPreset: "CALAVERA_INFERNAL",
    attackType: "DELETE_BLOCKS",
    attackIntervalMoves: 3,
    attackBlockCount: 4,
    timedAttackIntervalSec: 25,
    timedDeleteMin: 1,
    timedDeleteMax: 2,
    halfHpEnrageEnabled: true,
    nearDeathEnrageEnabled: true,
    nearDeathPointPenalty: 25,
    nearDeathArmorPercent: 40,
    rewardCoins: 600,
    visibilityScope: "GLOBAL",
    active: true,
    createdBy: ROOT_UID,
    createdAt: created,
  };

  await assertSucceeds(rootDb.collection("custom_bosses").doc("cboss_1").set(bossGlobal));
  await assertSucceeds(
    rootDb
      .collection("custom_bosses")
      .doc("cboss_priv")
      .set({ ...bossGlobal, bossId: "cboss_priv", visibilityScope: "PERSONAL" })
  );

  // Regular admin & normal user & unauth cannot create or delete
  await assertFails(
    regAdminDb
      .collection("custom_bosses")
      .doc("cboss_sub")
      .set({ ...bossGlobal, bossId: "cboss_sub", createdBy: REGULAR_ADMIN_UID })
  );
  await assertFails(bobDb.collection("custom_bosses").doc("cboss_1").delete());
  await assertFails(unauthDb.collection("custom_bosses").doc("cboss_1").get());

  // Visibility isolation
  await assertSucceeds(
    bobDb
      .collection("custom_bosses")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );
  await assertFails(bobDb.collection("custom_bosses").doc("cboss_priv").get());
  await assertFails(bobDb.collection("custom_bosses").where("active", "==", true).get());
  await assertSucceeds(rootDb.collection("custom_bosses").where("active", "==", true).get());

  // PlayerWallet accepts completedBossIds
  await assertSucceeds(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .collection("wallet")
      .doc("main")
      .set({
        coins: 500,
        ownedSkinIds: ["classic"],
        equippedSkinId: "classic",
        chestsOpened: 0,
        minigamesPlayed: 1,
        bestBlitzScore: 0,
        bestComboModeScore: 0,
        gemRushWins: 0,
        bossesDefeated: 1,
        bestBossRound: 4,
        completedBossIds: ["boss_1", "boss_4_calavera", "cboss_1"],
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(rootDb.collection("custom_bosses").doc("cboss_1").delete());
});

test("Supports 12x12 maps, 10x10 pieces, wide boss stats, and boss animations/scream events", async () => {
  const ROOT_UID = "owner_studio_uid";
  const created = new Date(Date.now() - 1000);
  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, { email: "xavicharro3000@gmail.com", email_verified: true })
    .firestore();

  // 12x12 map succeeds, 13x13 fails
  const map12Data = Array(144).fill(".").join(",");
  await assertSucceeds(
    rootDb.collection("custom_maps").doc("cmap_12").set({
      mapId: "cmap_12",
      name: "Arena Titan 12x12",
      subtitle: "Mapa gigante",
      boardSize: 12,
      tilemapData: map12Data,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );
  await assertFails(
    rootDb.collection("custom_maps").doc("cmap_13").set({
      mapId: "cmap_13",
      name: "Too Big",
      subtitle: "",
      boardSize: 13,
      tilemapData: map12Data,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // 10x10 piece succeeds, 11x11 fails
  const piece10Cells = [];
  for (let r = 0; r < 10; r++) {
    for (let c = 0; c < 10; c++) piece10Cells.push(`${r}:${c}`);
  }
  await assertSucceeds(
    rootDb.collection("custom_pieces").doc("cpiece_10").set({
      pieceId: "cpiece_10",
      name: "Bloque Total 10x10",
      colorIndex: 2,
      scale: 1,
      rows: 10,
      cols: 10,
      cellsData: piece10Cells.join(";"),
      includeInNormalPool: false,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );
  await assertFails(
    rootDb.collection("custom_pieces").doc("cpiece_11").set({
      pieceId: "cpiece_11",
      name: "Demasiado Grande",
      colorIndex: 2,
      scale: 1,
      rows: 11,
      cols: 11,
      cellsData: "0:0;10:10",
      includeInNormalPool: false,
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Custom boss with huge HP, custom animationsJson & screamEventsJson succeeds
  await assertSucceeds(
    rootDb.collection("custom_bosses").doc("cboss_studio").set({
      bossId: "cboss_studio",
      name: "Calavera Infinita",
      subtitle: "Animaciones y gritos propios",
      accentHex: "#FF3B5C",
      baseStyle: "SKULL",
      faceImageBase64: "",
      maxHp: 500000,
      damagePerLineBase: 120,
      attackPreset: "CALAVERA_INFERNAL",
      attackType: "DELETE_BLOCKS",
      attackIntervalMoves: 5,
      attackBlockCount: 12,
      timedAttackIntervalSec: 18,
      timedDeleteMin: 2,
      timedDeleteMax: 5,
      halfHpEnrageEnabled: true,
      nearDeathEnrageEnabled: true,
      nearDeathPointPenalty: 500,
      nearDeathArmorPercent: 50,
      rewardCoins: 25000,
      screamsEnabled: true,
      animationsJson: JSON.stringify([{ name: "GritoFuego", frameDurationMs: 200, frames: ["abc"] }]),
      screamEventsJson: JSON.stringify([
        { id: "s1", triggerHp: 250000, soundPresetId: "SKULL_SHRIEK", customAudioUri: "", customAudioLabel: "", animationName: "GritoFuego" }
      ]),
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  await assertSucceeds(rootDb.collection("custom_bosses").doc("cboss_studio").delete());
  await assertSucceeds(rootDb.collection("custom_maps").doc("cmap_12").delete());
  await assertSucceeds(rootDb.collection("custom_pieces").doc("cpiece_10").delete());
});

test("19. custom_chests: admins create GLOBAL chests, owner creates PERSONAL, non-admins read GLOBAL only", async () => {
  const ROOT_UID = "owner_chest_uid";
  const ROOT_EMAIL = "xavicharro3000@gmail.com";
  const ALICE_UID = "admin_chest_uid";
  const ALICE_EMAIL = "alice_admin@example.com";
  const BOB_UID = "player_chest_uid";
  const BOB_EMAIL = "bob_player@example.com";
  const rootDb = testEnv.authenticatedContext(ROOT_UID, { email: ROOT_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 1000);

  // Promote Alice to regular admin
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admin_emails").doc(ALICE_EMAIL).set({
      email: ALICE_EMAIL,
      addedBy: ROOT_UID,
      addedAt: created,
    });
  });

  const sampleLoot = JSON.stringify([
    {
      id: "l1",
      name: "50 Monedas",
      rarityId: "COMMON",
      colorHex: "#FFFFFF",
      coins: 50,
      cosmeticKind: "",
      cosmeticId: "",
      weight: 50,
      limitedTime: false,
      imageBase64: "",
    },
    {
      id: "l2",
      name: "Mega Sorpresa",
      rarityId: "MEGA_SURPRISE",
      colorHex: "#B517FF",
      coins: 300,
      cosmeticKind: "SKIN",
      cosmeticId: "skin_gold",
      weight: 10,
      limitedTime: true,
      imageBase64: "",
    },
  ]);

  // Regular admin can create a GLOBAL custom chest with red->green gradient
  await assertSucceeds(
    aliceDb.collection("custom_chests").doc("cchest_rg").set({
      chestId: "cchest_rg",
      name: "Cofre Rojo Verde",
      subtitle: "Gradiente especial limitado",
      priceCoins: 150,
      gradientStartHex: "#FF2E4C",
      gradientEndHex: "#22C55E",
      gradientDirection: "DIAGONAL",
      imageBase64: "",
      limitedTime: true,
      expiresAtMillis: Date.now() + 86400000,
      lootItemsJson: sampleLoot,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: ALICE_UID,
      createdAt: created,
    })
  );

  // Regular admin cannot create a PERSONAL custom chest
  await assertFails(
    aliceDb.collection("custom_chests").doc("cchest_alice_priv").set({
      chestId: "cchest_alice_priv",
      name: "Privado",
      subtitle: "",
      priceCoins: 0,
      gradientStartHex: "#FF2E4C",
      gradientEndHex: "#22C55E",
      gradientDirection: "VERTICAL",
      imageBase64: "",
      limitedTime: false,
      expiresAtMillis: 0,
      lootItemsJson: sampleLoot,
      visibilityScope: "PERSONAL",
      active: true,
      createdBy: ALICE_UID,
      createdAt: created,
    })
  );

  // Owner can create PERSONAL custom chest
  await assertSucceeds(
    rootDb.collection("custom_chests").doc("cchest_owner_priv").set({
      chestId: "cchest_owner_priv",
      name: "Cofre Secreto",
      subtitle: "Solo owner",
      priceCoins: 0,
      gradientStartHex: "#A855F7",
      gradientEndHex: "#FFD166",
      gradientDirection: "HORIZONTAL",
      imageBase64: "",
      limitedTime: false,
      expiresAtMillis: 0,
      lootItemsJson: sampleLoot,
      visibilityScope: "PERSONAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Regular player (Bob) cannot create or delete custom chests
  await assertFails(
    bobDb.collection("custom_chests").doc("cchest_bob").set({
      chestId: "cchest_bob",
      name: "Hack",
      subtitle: "",
      priceCoins: 0,
      gradientStartHex: "#FF0000",
      gradientEndHex: "#00FF00",
      gradientDirection: "VERTICAL",
      imageBase64: "",
      limitedTime: false,
      expiresAtMillis: 0,
      lootItemsJson: sampleLoot,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: BOB_UID,
      createdAt: created,
    })
  );
  await assertFails(bobDb.collection("custom_chests").doc("cchest_rg").delete());

  // Regular player can list active GLOBAL custom chests, cannot read PERSONAL
  const listSnap = await assertSucceeds(
    bobDb.collection("custom_chests")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );
  if (listSnap.size < 1) {
    throw new Error("Expected at least 1 GLOBAL custom chest in listSnap");
  }
  await assertFails(bobDb.collection("custom_chests").doc("cchest_owner_priv").get());

  // Admin can delete GLOBAL chest, cannot delete owner's PERSONAL chest
  await assertFails(aliceDb.collection("custom_chests").doc("cchest_owner_priv").delete());
  await assertSucceeds(aliceDb.collection("custom_chests").doc("cchest_rg").delete());
  await assertSucceeds(rootDb.collection("custom_chests").doc("cchest_owner_priv").delete());
});

test("Custom achievements allow admin GLOBAL and owner PERSONAL creation/deletion, player read, and reject non-admin writes", async () => {
  const created = new Date(Date.now() - 5000);
  const ROOT_UID = "root_admin_uid";
  const rootDb = testEnv
    .authenticatedContext(ROOT_UID, {
      email: "xavicharro3000@gmail.com",
      email_verified: true,
    })
    .firestore();

  // Promote Alice to regular admin
  await assertSucceeds(
    rootDb.collection("admin_emails").doc("alice.admin@gmail.com").set({
      email: "alice.admin@gmail.com",
      addedBy: ROOT_UID,
      createdAt: created,
    })
  );

  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice.admin@gmail.com",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Regular admin can create a GLOBAL custom achievement
  await assertSucceeds(
    aliceDb.collection("custom_achievements").doc("cach_lines_500").set({
      achievementId: "cach_lines_500",
      title: "Demoledor de Filas",
      description: "Rompé 500 filas en total.",
      badgeName: "Demoledor",
      tier: "GOLD",
      iconKind: "FLAME",
      accentHex: "#FFD166",
      secondaryHex: "#FF5E7E",
      emblemShape: "SHIELD",
      conditionType: "LINES_CLEARED",
      targetValue: 500,
      targetMeta: "",
      rewardCoins: 300,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: ALICE_UID,
      createdAt: created,
    })
  );

  // Regular admin cannot create a PERSONAL custom achievement
  await assertFails(
    aliceDb.collection("custom_achievements").doc("cach_alice_priv").set({
      achievementId: "cach_alice_priv",
      title: "Privado",
      description: "",
      badgeName: "Priv",
      tier: "BRONZE",
      iconKind: "STAR",
      accentHex: "#FFFFFF",
      secondaryHex: "#00E5FF",
      emblemShape: "CIRCLE",
      conditionType: "HIGH_SCORE",
      targetValue: 1000,
      targetMeta: "",
      rewardCoins: 50,
      visibilityScope: "PERSONAL",
      active: true,
      createdBy: ALICE_UID,
      createdAt: created,
    })
  );

  // Owner can create PERSONAL custom achievement (e.g., reach rank preset)
  await assertSucceeds(
    rootDb.collection("custom_achievements").doc("cach_owner_rank").set({
      achievementId: "cach_owner_rank",
      title: "Señor del Rango",
      description: "Alcanza el rango Diamante.",
      badgeName: "Diamante Pro",
      tier: "MYTHIC",
      iconKind: "CROWN",
      accentHex: "#73B9FF",
      secondaryHex: "#9B5DE5",
      emblemShape: "DIAMOND",
      conditionType: "REACH_RANK",
      targetValue: 4000,
      targetMeta: "Diamante",
      rewardCoins: 1000,
      visibilityScope: "PERSONAL",
      active: true,
      createdBy: ROOT_UID,
      createdAt: created,
    })
  );

  // Regular player cannot create or delete
  await assertFails(
    bobDb.collection("custom_achievements").doc("cach_bob").set({
      achievementId: "cach_bob",
      title: "Hack",
      description: "",
      badgeName: "Hack",
      tier: "GOLD",
      iconKind: "STAR",
      accentHex: "#FFFFFF",
      secondaryHex: "#FFFFFF",
      emblemShape: "CIRCLE",
      conditionType: "HIGH_SCORE",
      targetValue: 1,
      targetMeta: "",
      rewardCoins: 99999,
      visibilityScope: "GLOBAL",
      active: true,
      createdBy: BOB_UID,
      createdAt: created,
    })
  );
  await assertFails(bobDb.collection("custom_achievements").doc("cach_lines_500").delete());

  // Regular player can list active GLOBAL achievements, cannot read PERSONAL
  const listSnap = await assertSucceeds(
    bobDb.collection("custom_achievements")
      .where("active", "==", true)
      .where("visibilityScope", "==", "GLOBAL")
      .get()
  );
  if (listSnap.size < 1) {
    throw new Error("Expected at least 1 GLOBAL custom achievement in listSnap");
  }
  await assertFails(bobDb.collection("custom_achievements").doc("cach_owner_rank").get());

  // Admin can delete GLOBAL, cannot delete owner PERSONAL
  await assertFails(aliceDb.collection("custom_achievements").doc("cach_owner_rank").delete());
  await assertSucceeds(aliceDb.collection("custom_achievements").doc("cach_lines_500").delete());
  await assertSucceeds(rootDb.collection("custom_achievements").doc("cach_owner_rank").delete());
});







