const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_chess_123";
const BOB_UID = "bob_chess_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makeValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Grandmaster Student",
    chessLevel: "Tactical Strategist",
    puzzleRating: 1350,
    puzzleStreak: 3,
    bestPuzzleStreak: 7,
    dailyTargetMinutes: 20,
    todayMinutes: 10,
    learningStreakDays: 4,
    totalTrainingMinutes: 185,
    aiDifficultyTier: 2,
    preferredAiProvider: "GEMINI",
    preferredBoardTheme: "OBSIDIAN_GOLD",
    gamesPlayed: 5,
    wins: 3,
    losses: 1,
    draws: 1,
    puzzlesSolved: 18,
    puzzlesAttempted: 22,
    checkmatesSolved: 6,
    checkmatesAttempted: 8,
    endgamesCompleted: 2,
    calculationExercisesCompleted: 4,
    weakTacticalThemes: ["Zwischenzug", "Deflection"],
    masteredTacticalThemes: ["Fork", "Back-Rank"],
    commonMistakes: ["Moving before checking opponent threats"],
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated user cannot read or write user profiles, lessons, puzzles, or games", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("games").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("puzzleAttempts").get());
});

test("Owner can create and partially update UserProfile, while immutable fields and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      puzzleRating: 1385,
      puzzleStreak: 4,
      preferredAiProvider: "GROQ",
      preferredBoardTheme: "TOURNAMENT_GREEN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject unsupported board theme
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredBoardTheme: "UNKNOWN_THEME",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      puzzleRating: 1400,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access to profiles and subcollections is strictly denied", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(makeValidProfile(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("games").doc("game_1").set({
      pgn: "1. e4 e5 2. Nf3 Nc6",
      initialFen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
      playerColor: "WHITE",
      aiStyle: "TACTICAL",
      aiElo: 1200,
      result: "1-0",
      terminationReason: "Checkmate",
      accuracyPercent: 86,
      blunderCount: 0,
      mistakeCount: 1,
      inaccuracyCount: 2,
      analysisSummary: "Strong central control.",
      createdAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ puzzleRating: 3000, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("games").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("games").doc("game_1").get());
});

test("Owner can manage lessonProgress, puzzleAttempts, and saved games with Kotlin-mirrored payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Lesson progress (no `id` key because Kotlin uses @DocumentId)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("opening_italian").set({
      topicId: "opening_italian",
      branchId: "OPENING_MASTERY",
      phaseNumber: 2,
      status: "IN_PROGRESS",
      accuracyPercent: 75,
      attempts: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("opening_italian").update({
      status: "COMPLETED",
      accuracyPercent: 100,
      attempts: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject writing extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("opening_ruy").set({
      id: "opening_ruy",
      topicId: "opening_ruy",
      branchId: "OPENING_MASTERY",
      phaseNumber: 2,
      status: "IN_PROGRESS",
      accuracyPercent: 50,
      attempts: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Puzzle attempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("puzzleAttempts").doc("attempt_1").set({
      puzzleId: "tac_fork_01",
      theme: "Fork",
      difficulty: 2,
      solved: true,
      timeTakenMs: 14200,
      hintsUsed: 0,
      createdAt: created,
    })
  );

  // Puzzle attempt updates are immutable (forbidden)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("puzzleAttempts").doc("attempt_1").update({
      solved: false,
    })
  );

  // Saved game + query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("games").doc("game_101").set({
      pgn: "1. e4 e5 2. Nf3 Nc6 3. Bb5",
      initialFen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
      playerColor: "WHITE",
      aiStyle: "POSITIONAL",
      aiElo: 1400,
      result: "1-0",
      terminationReason: "Checkmate",
      accuracyPercent: 88,
      blunderCount: 0,
      mistakeCount: 1,
      inaccuracyCount: 1,
      analysisSummary: "Clean Ruy Lopez conversion.",
      createdAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("games").doc("game_101").update({
      accuracyPercent: 91,
      blunderCount: 0,
      mistakeCount: 0,
      inaccuracyCount: 1,
      analysisSummary: "Updated engine review: 91% accuracy.",
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("games").doc("game_101").update({
      result: "0-1",
      analysisSummary: "Tampered result",
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("games").orderBy("createdAt", "desc").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("puzzleAttempts").orderBy("createdAt", "desc").get()
  );
});
