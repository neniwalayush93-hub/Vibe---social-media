const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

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

function makeProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Eleanor Rosie",
    username: "eleanor_rosie",
    bio: "Videomaker & photographer",
    location: "Mumbai, India",
    avatarKey: "cinema",
    bannerKey: "royal_purple",
    accentTheme: "PURPLE",
    feedLayout: "IMMERSIVE",
    visibility: "PUBLIC",
    passions: ["Music", "Movie", "Design", "Tech"],
    socialInstagram: "eleanor_rosie",
    socialTwitter: "eleanor_r",
    socialWebsite: "vibe.creator",
    followersCount: 1320,
    followingCount: 120,
    likesCount: 2500,
    liveFlag: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makePost(uid, ts, visibility = "PUBLIC") {
  return {
    authorId: uid,
    authorName: "Charlotte Ava",
    authorUsername: "charlotte",
    authorAvatarKey: "cinema",
    caption: "Golden light behind the velvet curtains",
    mediaKey: "cinema",
    mediaType: "PHOTO",
    category: "Editorial",
    visibility,
    hashtags: ["studio", "portrait"],
    likesCount: 0,
    commentsCount: 0,
    sharesCount: 0,
    viewsCount: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write profiles, posts, stories, or conversations", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("stories").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("conversations").where("memberUids", "array-contains", ALICE_UID).get());
});

test("UserProfile create, update, theme customization, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accentTheme: "MAGENTA",
      feedLayout: "CLASSIC",
      passions: ["Music", "Gaming", "Wellness"],
      noteText: "Editing tonight's reel!",
      languagePref: "HI",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(makeProfile(BOB_UID, new Date(Date.now() + 60000)))
  );

  // Reject Bob mutating Alice's profile
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Public query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("users").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("users").get());
});

test("Posts CRUD, engagement counters, privacy isolation, and comments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Public post create & query with filter/location/audio fields
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      ...makePost(ALICE_UID, ts, "PUBLIC"),
      filterName: "Violet",
      locationTag: "Mumbai, India",
      audioTrack: "Midnight Synth",
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").update({
      caption: "Updated caption with filter",
      filterName: "Moody",
      locationTag: "Marine Drive",
      audioTrack: "Lo-Fi Rain",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(bobDb.collection("posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("posts").get());

  // Reject extra id field matching @DocumentId trap
  await assertFails(
    aliceDb.collection("posts").doc("post_bad").set({
      id: "post_bad",
      ...makePost(ALICE_UID, ts, "PUBLIC"),
    })
  );

  // Bob can increment likesCount by 1 on public post, cannot tamper caption or jump by 100
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 100,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      caption: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can comment on public post
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      authorId: BOB_UID,
      authorName: "Bob",
      authorAvatarKey: "night",
      text: "Amazing shot!",
      visibility: "PUBLIC",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").collection("comments").where("visibility", "==", "PUBLIC").get()
  );

  // Private post isolation
  await assertSucceeds(aliceDb.collection("posts").doc("post_priv").set(makePost(ALICE_UID, ts, "PRIVATE")));
  await assertFails(bobDb.collection("posts").doc("post_priv").get());
  await assertSucceeds(aliceDb.collection("posts").where("authorId", "==", ALICE_UID).get());
});

test("Stories and owner-scoped interactions (following, saved, liked, notifications)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorUsername: "alice",
      authorAvatarKey: "cinema",
      mediaKey: "friends",
      caption: "Evening vibes",
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("stories").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("stories").doc("story_1").delete());

  // Saved / following / liked owner isolation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved").doc("post_1").set({
      userId: ALICE_UID,
      targetId: "post_1",
      label: "Editorial",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved").get());

  // Notification readFlag update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").set({
      userId: ALICE_UID,
      title: "New like",
      body: "Bob liked your post",
      type: "LIKE",
      readFlag: false,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").update({
      readFlag: true,
    })
  );
});

test("Conversations and direct messages enforce memberUids isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext("eve_uid_003").firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      peerName: "Bob",
      peerHandle: "bob_creator",
      peerAvatarKey: "night",
      lastMessage: "Hey!",
      lastSenderId: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Alice",
      text: "Hey Bob, loved your reel!",
      createdAt: ts,
    })
  );

  // Member queries succeed
  await assertSucceeds(
    bobDb.collection("conversations").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc("conv_1").collection("messages")
      .where("memberUids", "array-contains", BOB_UID).get()
  );

  // Non-member denied
  await assertFails(eveDb.collection("conversations").doc("conv_1").get());
  await assertFails(
    eveDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").get()
  );
});
