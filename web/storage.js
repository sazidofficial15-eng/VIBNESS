const STORAGE_KEY = "vibness_web_v3";
const IDB_NAME = "vibness_media_db";
const IDB_STORE = "blobs";

export const VIBNESS_SEND_MONEY_NUMBER = "01577036770";
export const VERIFIED_BADGE_FEE_BDT = 499;
export const VIBNESS_APK_DOWNLOAD_URL = "https://github.com/sazidofficial15-eng/VIBNESS/releases/latest/download/Vibness.apk";
export const VIBNESS_RELEASES_URL = "https://github.com/sazidofficial15-eng/VIBNESS/releases";

export const PAYMENT_METHODS = {
  BKASH: { id: "BKASH", displayName: "bKash", subtitle: "Send Money • Personal", color: "#E2136E", dark: "#9E0B4B" },
  NAGAD: { id: "NAGAD", displayName: "Nagad", subtitle: "Send Money • Personal", color: "#F76B1C", dark: "#B33E09" },
  ROCKET: { id: "ROCKET", displayName: "Rocket", subtitle: "Send Money • Personal", color: "#8C3494", dark: "#5D1F63" },
  UPAY: { id: "UPAY", displayName: "Upay", subtitle: "Send Money • Personal", color: "#0066CC", dark: "#003F80" }
};

function defaultStoreState() {
  return {
    activeUid: null,
    users: {},
    credentials: {},
    posts: [],
    stories: [],
    chats: [],
    chatMessages: {},
    signalsByUser: {},
    notificationsByUser: {},
    promotionsByUser: {},
    verificationByUser: {}
  };
}

export function loadStore() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultStoreState();
    const parsed = JSON.parse(raw);
    return { ...defaultStoreState(), ...parsed };
  } catch {
    return defaultStoreState();
  }
}

export function saveStore(state) {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (err) {
    console.warn("Unable to save Vibness localStorage state:", err);
  }
}

// Pure-JS SHA-256 fallback in case crypto.subtle is unavailable on non-HTTPS origins
function sha256Fallback(ascii) {
  const rightRotate = (value, amount) => (value >>> amount) | (value << (32 - amount));
  const mathPow = Math.pow;
  const maxWord = mathPow(2, 32);
  let result = "";
  const words = [];
  const asciiBitLength = ascii.length * 8;
  const hash = [];
  const k = [];
  let primeCounter = 0;
  const isComposite = {};
  for (let candidate = 2; primeCounter < 64; candidate++) {
    if (!isComposite[candidate]) {
      for (let i = 0; i < 313; i += candidate) isComposite[i] = candidate;
      hash[primeCounter] = (mathPow(candidate, 0.5) * maxWord) | 0;
      k[primeCounter++] = (mathPow(candidate, 1 / 3) * maxWord) | 0;
    }
  }
  ascii += "\x80";
  while ((ascii.length % 64) - 56) ascii += "\x00";
  for (let i = 0; i < ascii.length; i++) {
    const j = ascii.charCodeAt(i);
    words[i >> 2] |= j << (((3 - i) % 4) * 8);
  }
  words[words.length] = (asciiBitLength / maxWord) | 0;
  words[words.length] = asciiBitLength;

  for (let j = 0; j < words.length;) {
    const w = words.slice(j, (j += 16));
    const oldHash = hash.slice(0);
    for (let i = 0; i < 64; i++) {
      const w15 = w[i - 15], w2 = w[i - 2];
      const a = hash[0], e = hash[4];
      const temp1 =
        hash[7] +
        (rightRotate(e, 6) ^ rightRotate(e, 11) ^ rightRotate(e, 25)) +
        ((e & hash[5]) ^ (~e & hash[6])) +
        k[i] +
        (w[i] = i < 16 ? w[i] : (w[i - 16] + (rightRotate(w15, 7) ^ rightRotate(w15, 18) ^ (w15 >>> 3)) + w[i - 7] + (rightRotate(w2, 17) ^ rightRotate(w2, 19) ^ (w2 >>> 10))) | 0);
      const temp2 =
        (rightRotate(a, 2) ^ rightRotate(a, 13) ^ rightRotate(a, 22)) +
        ((a & hash[1]) ^ (a & hash[2]) ^ (hash[1] & hash[2]));
      hash.unshift((temp1 + temp2) | 0);
      hash[4] = (hash[4] + temp1) | 0;
      hash.pop();
    }
    for (let i = 0; i < 8; i++) hash[i] = (hash[i] + oldHash[i]) | 0;
  }
  for (let i = 0; i < 8; i++) {
    for (let j = 3; j + 1; j--) {
      const b = (hash[i] >> (j * 8)) & 255;
      result += (b < 16 ? "0" : "") + b.toString(16);
    }
  }
  return result;
}

export async function hashPassword(password) {
  try {
    if (window.crypto && window.crypto.subtle) {
      const bytes = new TextEncoder().encode(password);
      const digest = await window.crypto.subtle.digest("SHA-256", bytes);
      return Array.from(new Uint8Array(digest))
        .map((b) => b.toString(16).padStart(2, "0"))
        .join("");
    }
  } catch {
    // Fallback below
  }
  return sha256Fallback(unescape(encodeURIComponent(password)));
}

// IndexedDB Blob storage for images, videos, and voice clips
const mediaUrlCache = new Map();

function openMediaDb() {
  return new Promise((resolve, reject) => {
    if (!("indexedDB" in window)) {
      reject(new Error("IndexedDB unavailable"));
      return;
    }
    const req = window.indexedDB.open(IDB_NAME, 1);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(IDB_STORE)) {
        db.createObjectStore(IDB_STORE);
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function persistMediaBlob(blob, prefix = "media") {
  const key = `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
  const ref = `idb://${key}`;
  try {
    const db = await openMediaDb();
    await new Promise((resolve, reject) => {
      const tx = db.transaction(IDB_STORE, "readwrite");
      tx.objectStore(IDB_STORE).put(blob, key);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
    const url = URL.createObjectURL(blob);
    mediaUrlCache.set(ref, url);
    return ref;
  } catch {
    // Fallback to DataURL if IndexedDB fails
    return await new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = () => resolve(typeof reader.result === "string" ? reader.result : "");
      reader.onerror = () => resolve("");
      reader.readAsDataURL(blob);
    });
  }
}

export async function hydrateMediaRefs(refs) {
  const unique = [...new Set(refs.filter((r) => typeof r === "string" && r.startsWith("idb://") && !mediaUrlCache.has(r)))];
  if (!unique.length) return false;
  let loadedAny = false;
  try {
    const db = await openMediaDb();
    await Promise.all(
      unique.map(
        (ref) =>
          new Promise((resolve) => {
            const key = ref.slice("idb://".length);
            const tx = db.transaction(IDB_STORE, "readonly");
            const req = tx.objectStore(IDB_STORE).get(key);
            req.onsuccess = () => {
              if (req.result) {
                mediaUrlCache.set(ref, URL.createObjectURL(req.result));
                loadedAny = true;
              }
              resolve();
            };
            req.onerror = () => resolve();
          })
      )
    );
  } catch {
    // Ignore IDB hydration errors
  }
  return loadedAny;
}

export function resolveMediaSrc(ref) {
  if (!ref) return null;
  if (ref.startsWith("idb://")) {
    return mediaUrlCache.get(ref) || null;
  }
  return ref;
}

export function makeId(prefix = "id") {
  if (window.crypto && typeof window.crypto.randomUUID === "function") {
    return `${prefix}_${window.crypto.randomUUID()}`;
  }
  return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 9)}`;
}
