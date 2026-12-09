import { test, before, after, describe } from "node:test";
import fs from "node:fs";
import { createRequire } from "node:module";

const require = createRequire("/usr/local/lib/node_modules/@firebase/rules-unit-testing/dist/index.cjs.js");
const { initializeTestEnvironment, assertFails, assertSucceeds } = require("@firebase/rules-unit-testing");
const firebase = require("firebase/compat/app");
require("firebase/compat/firestore");

const PROJECT_ID = "com-aistudio-vibness-xkp-a17df";
const DATABASE_ID = "ai-studio-android-vibness-214f72f0-ef1b-4e7f-bece-29dffc31adcd";

let testEnv;

function dbFor(uid) {
  return uid
    ? testEnv.authenticatedContext(uid).firestore()
    : testEnv.unauthenticatedContext().firestore();
}

const serverTimestamp = () => firebase.firestore.FieldValue.serverTimestamp();

function validUserProfile(uid, verified = false) {
  return {
    userId: uid,
    fullName: "Rafiq Hasan",
    username: "@rafiq.bd",
    bio: "Creator in Dhaka",
    verified,
    phoneVerified: false,
    avatarUriString: "",
    coverBannerUriString: "",
    followersCount: 0,
    followingCount: 0,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validPrivateContact(uid) {
  return {
    userId: uid,
    phoneNumber: "01711223344",
    otpCode: "482910",
    otpPurpose: "Registration",
    passwordHash: "a1b2c3d4e5f600112233445566778899",
    phoneVerified: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validPost(uid) {
  return {
    userId: uid,
    creatorName: "Rafiq Hasan",
    creatorHandle: "@rafiq.bd",
    creatorVerified: false,
    creatorAvatarUri: "",
    type: "LONG_VIDEO",
    title: "Dhaka Tech Vlog",
    caption: "Hello Vibness!",
    keywords: ["tech", "dhaka", "vlog"],
    hashtags: ["#tech", "#vlog"],
    durationText: "08:45",
    mediaUriString: "",
    sharesCount: 0,
    viewsCount: 0,
    promoted: false,
    promotionMethod: "",
    promotionStatusLabel: "",
    promotionAmountBdt: 0,
    promotionDurationDays: 0,
    promotionReach: "",
    promotionReceiver: "",
    promotionSenderPhone: "",
    promotionTrxId: "",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

before(async () => {
  const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      databaseId: DATABASE_ID,
      host,
      port: Number(portStr),
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

describe("Vibness Firestore Security Rules", () => {
  test("Unauthenticated users cannot read or write any collection", async () => {
    const anonDb = dbFor(null);
    await assertFails(anonDb.collection("users").doc("alice").get());
    await assertFails(anonDb.collection("users").doc("alice").set(validUserProfile("alice")));
    await assertFails(anonDb.collection("posts").doc("post1").get());
  });

  test("User profile supports Edit Profile verified toggle while enforcing owner-only PII contact privacy", async () => {
    await testEnv.clearFirestore();
    const aliceDb = dbFor("alice");
    const bobDb = dbFor("bob");

    // Initial creation must start unverified
    await assertFails(aliceDb.collection("users").doc("alice").set(validUserProfile("alice", true)));
    await assertSucceeds(aliceDb.collection("users").doc("alice").set(validUserProfile("alice", false)));

    // Owner can toggle Verified Badge ON/OFF in Edit Profile
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        verified: true,
        bio: "Updated Crimson Pulse creator",
        updatedAt: serverTimestamp(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        verified: false,
        updatedAt: serverTimestamp(),
      })
    );

    // Bob can read Alice's public profile, but cannot write it
    await assertSucceeds(bobDb.collection("users").doc("alice").get());
    await assertFails(bobDb.collection("users").doc("alice").update({ fullName: "Hacked" }));

    // Private contact (phone + OTP + passwordHash) is strictly owner-only
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").collection("private").doc("contact").set(validPrivateContact("alice"))
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").collection("private").doc("contact").get()
    );
    await assertFails(
      bobDb.collection("users").doc("alice").collection("private").doc("contact").get()
    );
    await assertFails(
      bobDb.collection("users").doc("alice").collection("private").doc("contact").set(validPrivateContact("alice"))
    );
  });

  test("Posts support keywords/hashtags, +1 views/shares, likes, comments, and promotions to 01577036770", async () => {
    await testEnv.clearFirestore();
    const aliceDb = dbFor("alice");
    const bobDb = dbFor("bob");

    await assertSucceeds(aliceDb.collection("posts").doc("post_1").set(validPost("alice")));

    // Bob cannot delete or edit caption of Alice's post
    await assertFails(bobDb.collection("posts").doc("post_1").delete());
    await assertFails(
      bobDb.collection("posts").doc("post_1").update({ caption: "Tampered", updatedAt: serverTimestamp() })
    );

    // Bob can increment sharesCount (+1), viewsCount (+1), like, and comment
    await assertSucceeds(
      bobDb.collection("posts").doc("post_1").update({ sharesCount: 1, updatedAt: serverTimestamp() })
    );
    await assertSucceeds(
      bobDb.collection("posts").doc("post_1").update({ viewsCount: 1, updatedAt: serverTimestamp() })
    );
    await assertFails(
      bobDb.collection("posts").doc("post_1").update({ viewsCount: 99, updatedAt: serverTimestamp() })
    );
    await assertSucceeds(
      bobDb.collection("post_likes").doc("post_1_bob").set({
        postId: "post_1",
        userId: "bob",
        createdAt: serverTimestamp(),
      })
    );
    await assertFails(
      bobDb.collection("post_likes").doc("post_1_alice").set({
        postId: "post_1",
        userId: "alice",
        createdAt: serverTimestamp(),
      })
    );
    await assertSucceeds(
      bobDb.collection("post_comments").doc("cmt_1").set({
        postId: "post_1",
        userId: "bob",
        authorName: "Bob",
        authorHandle: "@bob",
        authorVerified: false,
        text: "Awesome video!",
        createdAt: serverTimestamp(),
      })
    );

    // Alice can submit promotion to 01577036770
    await assertSucceeds(
      aliceDb.collection("promotions").doc("promo_1").set({
        userId: "alice",
        postId: "post_1",
        durationDays: 5,
        budgetBdt: 500,
        estimatedReach: "3.8K – 9.5K people",
        paymentMethod: "BKASH",
        receiverNumber: "01577036770",
        senderPhoneNumber: "01711223344",
        transactionId: "BKH778899",
        statusLabel: "Promoted (Pending Verification / Active)",
        createdAt: serverTimestamp(),
      })
    );
    // Bob cannot read Alice's promotion payment record
    await assertFails(bobDb.collection("promotions").doc("promo_1").get());
  });

  test("Chats support text, voice messages, and call logs restricted to memberUids", async () => {
    await testEnv.clearFirestore();
    const aliceDb = dbFor("alice");
    const bobDb = dbFor("bob");
    const charlieDb = dbFor("charlie");

    const chatDoc = {
      memberUids: ["alice", "bob"],
      creatorAId: "alice",
      creatorAName: "Alice",
      creatorAHandle: "@alice",
      creatorAVerified: false,
      creatorAAvatar: "",
      creatorBId: "bob",
      creatorBName: "Bob",
      creatorBHandle: "@bob",
      creatorBVerified: false,
      creatorBAvatar: "",
      lastMessageText: "",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };

    await assertSucceeds(aliceDb.collection("chats").doc("chat_ab").set(chatDoc));
    await assertSucceeds(
      bobDb.collection("chats").doc("chat_ab").collection("messages").doc("msg_text").set({
        chatId: "chat_ab",
        senderId: "bob",
        memberUids: ["alice", "bob"],
        text: "Hey Alice!",
        messageType: "TEXT",
        voiceDurationSec: 0,
        voiceUriString: "",
        createdAt: serverTimestamp(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("chats").doc("chat_ab").collection("messages").doc("msg_voice").set({
        chatId: "chat_ab",
        senderId: "alice",
        memberUids: ["alice", "bob"],
        text: "Voice message (00:05)",
        messageType: "VOICE",
        voiceDurationSec: 5,
        voiceUriString: "file:///data/user/0/voice.m4a",
        createdAt: serverTimestamp(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("chats").doc("chat_ab").collection("messages").doc("msg_call").set({
        chatId: "chat_ab",
        senderId: "alice",
        memberUids: ["alice", "bob"],
        text: "Video Call • 01:12",
        messageType: "CALL",
        voiceDurationSec: 72,
        voiceUriString: "",
        createdAt: serverTimestamp(),
      })
    );

    // Charlie (non-member) cannot read chat or messages
    await assertFails(charlieDb.collection("chats").doc("chat_ab").get());
    await assertFails(
      charlieDb.collection("chats").doc("chat_ab").collection("messages").doc("msg_voice").get()
    );
  });
});
