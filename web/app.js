import {
  CONTENT_TYPES,
  boostSearchedQuery,
  boostSignals,
  emptySignals,
  estimateReachRange,
  formatDurationMmSs,
  parseHashtags,
  parseKeywords
} from "./recommendation.js";
import {
  VERIFIED_BADGE_FEE_BDT,
  VIBNESS_SEND_MONEY_NUMBER,
  hashPassword,
  hydrateMediaRefs,
  loadStore,
  makeId,
  persistMediaBlob,
  resolveMediaSrc,
  saveStore
} from "./storage.js";
import {
  computeProfileCompletion,
  esc,
  renderAuthScreen,
  renderCallOverlay,
  renderIntroScreen,
  renderMainShell,
  renderModal,
  renderSmsToast,
  renderStoryViewer
} from "./ui.js";

const appRoot = document.getElementById("app-root");
const smsToastRoot = document.getElementById("sms-toast-root");
const modalRoot = document.getElementById("modal-root");
const callOverlayRoot = document.getElementById("call-overlay-root");
const snackbarRoot = document.getElementById("snackbar-root");

let store = loadStore();
const pendingOtps = {};

const ui = {
  showIntro: true,
  authMode: "LOGIN",
  authError: null,
  smsToast: null,
  selectedTab: tabFromHash(window.location.hash),
  selectedFeedFilter: null,
  feedSortMode: "FOR_YOU",
  searchQuery: "",
  msgSearchQuery: "",
  activeChatId: null,
  profileTab: 0,
  pausedReels: {},
  reelsMuted: false,
  modal: null,
  settingsMsg: null,
  commentPostId: null,
  videoPlayerPostId: null,
  openMenuPostId: null,
  editPostDraft: null,
  sharePostId: null,
  createDraft: defaultCreateDraft("TEXT"),
  editProfileDraft: null,
  promotionDraft: null,
  verificationDraft: null,
  analyticsFilter: "ALL",
  storyDraft: null,
  activeStoryIndex: null,
  isRecordingVoice: false,
  isMicHardware: false,
  recordingSeconds: 0,
  playingVoiceId: null,
  activeCall: null,
  snackbarTimer: null
};

const authDrafts = {
  loginPhone: "",
  regStep: 1,
  regFullName: "",
  regUsername: "",
  regEmail: "",
  regDob: "",
  regGender: "",
  regCity: "",
  regHometown: "",
  regCountry: "",
  regPhone: "",
  regOtp: "",
  regOtpVerified: false,
  regVerifiedPhone: "",
  regPassword: "",
  regConfirmPassword: "",
  forgotPhone: "",
  forgotOtp: ""
};

let mediaRecorder = null;
let recordedChunks = [];
let recStream = null;
let recTimer = null;
let voiceAudioEl = null;
let voiceFallbackTimer = null;
let callConnectTimer = null;
let callTickTimer = null;
let callWebcamStream = null;
let storyAutoTimer = null;

function activeStoriesList() {
  const now = Date.now();
  return (store.stories || []).filter((s) => !s.expiresAtMillis || s.expiresAtMillis > now);
}

function stopStoryAutoTimer() {
  if (storyAutoTimer) {
    clearTimeout(storyAutoTimer);
    storyAutoTimer = null;
  }
}

function startStoryAutoTimer() {
  stopStoryAutoTimer();
  const list = activeStoriesList();
  if (ui.activeStoryIndex === null || !list[ui.activeStoryIndex]) return;
  storyAutoTimer = setTimeout(() => {
    const nextIdx = (ui.activeStoryIndex ?? 0) + 1;
    if (nextIdx < activeStoriesList().length) {
      ui.activeStoryIndex = nextIdx;
      markStoryViewed(nextIdx);
      startStoryAutoTimer();
    } else {
      ui.activeStoryIndex = null;
      stopStoryAutoTimer();
    }
    render();
  }, 5000);
}

function markStoryViewed(idx) {
  const u = getActiveUser();
  const list = activeStoriesList();
  const st = list[idx];
  if (!u || !st) return;
  st.viewerIds = Array.isArray(st.viewerIds) ? st.viewerIds : [];
  if (!st.viewerIds.includes(u.id)) {
    st.viewerIds.push(u.id);
    persist();
  }
}

function defaultCreateDraft(type = "TEXT") {
  return {
    type,
    title: "",
    caption: "",
    keywords: "",
    hashtags: "",
    audience: "PUBLIC",
    duration: type === "REEL" ? "0:30" : type === "LONG_VIDEO" ? "08:45" : "",
    mediaFile: null,
    mediaPreviewUrl: null
  };
}

function tabFromHash(hash) {
  const clean = (hash || "").replace(/^#\/?/, "").split("/")[0].toUpperCase();
  if (["HOME", "REELS", "ANALYTICS", "MESSAGES", "PROFILE"].includes(clean)) return clean;
  return "HOME";
}

function syncHashWithTab(tab) {
  const target = `#/${tab.toLowerCase()}`;
  if (window.location.hash !== target) {
    window.history.replaceState(null, "", target);
  }
}

function getActiveUser() {
  return store.activeUid ? store.users[store.activeUid] || null : null;
}

function normalizePhone(raw) {
  return String(raw || "").replace(/\D/g, "");
}

function isValidPhone(digits) {
  return digits.length >= 10 && digits.length <= 13;
}

function normalizeUsername(raw) {
  const trimmed = String(raw || "").trim().replace(/\s+/g, "").toLowerCase();
  if (!trimmed) return "";
  return trimmed.startsWith("@") ? trimmed : `@${trimmed}`;
}

function persist() {
  saveStore(store);
}

function showToast(msg) {
  if (ui.snackbarTimer) clearTimeout(ui.snackbarTimer);
  snackbarRoot.innerHTML = `<div class="snackbar-pill">${esc(msg)}</div>`;
  ui.snackbarTimer = setTimeout(() => {
    snackbarRoot.innerHTML = "";
  }, 3000);
}

function pushNotification(uid, { type, title, message, relatedPostId = null, relatedChatId = null }) {
  if (!uid) return;
  const list = store.notificationsByUser[uid] || [];
  store.notificationsByUser[uid] = [
    {
      id: makeId("notif"),
      type,
      title,
      message,
      timestamp: "Just now",
      relatedPostId,
      relatedChatId,
      isRead: false
    },
    ...list
  ].slice(0, 50);
  persist();
}

function render(preserveFocusId = null) {
  const activeEl = preserveFocusId ? document.getElementById(preserveFocusId) : document.activeElement;
  const focusId = activeEl && activeEl.id ? activeEl.id : null;
  const selStart = activeEl && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;
  const prevReelsScroll = document.querySelector(".reels-viewport")?.scrollTop ?? null;

  const activeUser = getActiveUser();
  if (ui.showIntro) {
    appRoot.innerHTML = renderIntroScreen();
    modalRoot.innerHTML = "";
    callOverlayRoot.innerHTML = "";
    smsToastRoot.innerHTML = "";
    return;
  }

  if (!activeUser) {
    appRoot.innerHTML = renderAuthScreen(ui, authDrafts);
    smsToastRoot.innerHTML = renderSmsToast(ui.smsToast);
    modalRoot.innerHTML = "";
    callOverlayRoot.innerHTML = "";
  } else {
    smsToastRoot.innerHTML = "";
    appRoot.innerHTML = renderMainShell(store, ui, activeUser);
    modalRoot.innerHTML = renderModal(store, ui, activeUser);
    callOverlayRoot.innerHTML = ui.activeCall
      ? renderCallOverlay(ui.activeCall)
      : renderStoryViewer(store.stories, ui, activeUser);
    attachMediaInputs();
    attachSliders();
    attachWebcamIfActive();
    const scrollBox = document.getElementById("messages-scroll-box");
    if (scrollBox) scrollBox.scrollTop = scrollBox.scrollHeight;
    if (prevReelsScroll !== null) {
      const nextReels = document.querySelector(".reels-viewport");
      if (nextReels) nextReels.scrollTop = prevReelsScroll;
    }
    attachReelsPlaybackSync();
  }

  if (focusId) {
    const restored = document.getElementById(focusId);
    if (restored) {
      restored.focus();
      if (selStart !== null && typeof restored.setSelectionRange === "function") {
        try { restored.setSelectionRange(selStart, selStart); } catch {}
      }
    }
  }
}

let reelsScrollDebounce = null;
function syncVisibleReelAudio() {
  const viewport = document.querySelector(".reels-viewport");
  if (!viewport || ui.selectedTab !== "REELS") return;
  const vpRect = viewport.getBoundingClientRect();
  const vpCenter = vpRect.top + vpRect.height / 2;
  const slides = Array.from(viewport.querySelectorAll(".reel-slide"));
  let activeSlide = null;
  let bestDist = Infinity;
  for (const s of slides) {
    const r = s.getBoundingClientRect();
    const dist = Math.abs(r.top + r.height / 2 - vpCenter);
    if (dist < bestDist) {
      bestDist = dist;
      activeSlide = s;
    }
  }
  for (const s of slides) {
    const video = s.querySelector("video.reel-video-bg");
    if (!video) continue;
    const reelId = s.dataset.reelId;
    const isPaused = !!ui.pausedReels[reelId];
    if (s === activeSlide && !isPaused && !ui.modal) {
      video.volume = 1.0;
      video.muted = !!ui.reelsMuted;
      const playPromise = video.play();
      if (playPromise && typeof playPromise.catch === "function") {
        playPromise.catch(() => {
          if (!video.muted) {
            ui.reelsMuted = true;
            video.muted = true;
            video.play().catch(() => {});
            const muteBtns = document.querySelectorAll("[data-action='toggle-reel-mute']");
            muteBtns.forEach((btn) => {
              btn.setAttribute("aria-label", "Unmute reel sound");
              const span = btn.querySelector("span");
              if (span) span.textContent = "Muted";
            });
          }
        });
      }
    } else {
      video.pause();
    }
  }
}

function attachReelsPlaybackSync() {
  const viewport = document.querySelector(".reels-viewport");
  if (!viewport) return;
  if (!viewport.dataset.soundBound) {
    viewport.dataset.soundBound = "1";
    viewport.addEventListener("scroll", () => {
      if (reelsScrollDebounce) clearTimeout(reelsScrollDebounce);
      reelsScrollDebounce = setTimeout(syncVisibleReelAudio, 120);
    }, { passive: true });
  }
  syncVisibleReelAudio();
}

function attachMediaInputs() {
  const cpFile = document.getElementById("cp-media-file");
  if (cpFile) {
    cpFile.onchange = (e) => {
      syncCreateDraftInputsFromDom();
      const file = e.target.files?.[0];
      if (!file) return;
      ui.createDraft.mediaFile = file;
      ui.createDraft.mediaPreviewUrl = URL.createObjectURL(file);
      render();
    };
  }
  const epAvatar = document.getElementById("ep-avatar-file");
  if (epAvatar) {
    epAvatar.onchange = (e) => {
      syncEditDraftInputsFromDom();
      const file = e.target.files?.[0];
      if (!file || !ui.editProfileDraft) return;
      ui.editProfileDraft.avatarFile = file;
      ui.editProfileDraft.avatarPreviewUrl = URL.createObjectURL(file);
      render();
    };
  }
  const epBanner = document.getElementById("ep-banner-file");
  if (epBanner) {
    epBanner.onchange = (e) => {
      syncEditDraftInputsFromDom();
      const file = e.target.files?.[0];
      if (!file || !ui.editProfileDraft) return;
      ui.editProfileDraft.bannerFile = file;
      ui.editProfileDraft.bannerPreviewUrl = URL.createObjectURL(file);
      render();
    };
  }
  const storyFile = document.getElementById("story-media-file");
  if (storyFile && ui.storyDraft) {
    storyFile.onchange = (e) => {
      const txtEl = document.getElementById("story-text-input");
      if (txtEl) ui.storyDraft.text = txtEl.value;
      const file = e.target.files?.[0];
      if (!file) return;
      ui.storyDraft.mediaFile = file;
      ui.storyDraft.mediaPreviewUrl = URL.createObjectURL(file);
      render();
    };
  }
  const chatPhoto = document.getElementById("chat-photo-file");
  if (chatPhoto) {
    chatPhoto.onchange = async (e) => {
      const file = e.target.files?.[0];
      const chatId = ui.activeChatId;
      if (!file || !chatId) return;
      const ref = await persistMediaBlob(file, "chat_img");
      appendMessage(chatId, {
        text: `Photo: ${file.name || "image.jpg"}`,
        messageType: "IMAGE",
        attachmentRef: ref,
        attachmentName: file.name || "photo.jpg",
        attachmentMimeType: file.type || "image/jpeg"
      });
      showToast("Photo sent!");
      render();
    };
  }
  const chatDoc = document.getElementById("chat-doc-file");
  if (chatDoc) {
    chatDoc.onchange = async (e) => {
      const file = e.target.files?.[0];
      const chatId = ui.activeChatId;
      if (!file || !chatId) return;
      const ref = await persistMediaBlob(file, "chat_file");
      appendMessage(chatId, {
        text: `File: ${file.name || "document"}`,
        messageType: "FILE",
        attachmentRef: ref,
        attachmentName: file.name || "attachment",
        attachmentMimeType: file.type || "application/octet-stream"
      });
      showToast("File sent!");
      render();
    };
  }
}

function attachSliders() {
  const dur = document.getElementById("promo-duration-slider");
  if (dur && ui.promotionDraft) {
    dur.oninput = (e) => {
      ui.promotionDraft.durationDays = Number(e.target.value);
      render("promo-duration-slider");
    };
  }
  const bud = document.getElementById("promo-budget-slider");
  if (bud && ui.promotionDraft) {
    bud.oninput = (e) => {
      ui.promotionDraft.budgetBdt = Number(e.target.value);
      render("promo-budget-slider");
    };
  }
}

function attachWebcamIfActive() {
  const videoEl = document.getElementById("call-webcam-video");
  if (videoEl && callWebcamStream && ui.activeCall?.isVideoCall && ui.activeCall?.isCameraEnabled) {
    videoEl.srcObject = callWebcamStream;
  }
}

function syncCreateDraftInputsFromDom() {
  if (ui.modal !== "CREATE_POST") return;
  const titleEl = document.getElementById("cp-title");
  const capEl = document.getElementById("cp-caption");
  const kwEl = document.getElementById("cp-keywords");
  const tagEl = document.getElementById("cp-hashtags");
  const durEl = document.getElementById("cp-duration");
  if (titleEl) ui.createDraft.title = titleEl.value;
  if (capEl) ui.createDraft.caption = capEl.value;
  if (kwEl) ui.createDraft.keywords = kwEl.value;
  if (tagEl) ui.createDraft.hashtags = tagEl.value;
  if (durEl) ui.createDraft.duration = durEl.value;
}

function syncEditPostDraftInputsFromDom() {
  if (ui.modal !== "EDIT_POST" || !ui.editPostDraft) return;
  const t = document.getElementById("epost-title");
  const c = document.getElementById("epost-caption");
  const kw = document.getElementById("epost-keywords");
  const ht = document.getElementById("epost-hashtags");
  if (t) ui.editPostDraft.title = t.value;
  if (c) ui.editPostDraft.caption = c.value;
  if (kw) ui.editPostDraft.keywords = kw.value;
  if (ht) ui.editPostDraft.hashtags = ht.value;
}

function buildPostLink(postId) {
  const base = `${window.location.origin}${window.location.pathname}`;
  return `${base}#/home?post=${encodeURIComponent(postId)}`;
}

function copyTextSafe(text) {
  if (navigator.clipboard?.writeText) {
    navigator.clipboard.writeText(text).catch(() => {});
  }
}

function syncEditDraftInputsFromDom() {
  if (ui.modal !== "EDIT_PROFILE" || !ui.editProfileDraft) return;
  const n = document.getElementById("ep-name");
  const u = document.getElementById("ep-username");
  const em = document.getElementById("ep-email");
  const dob = document.getElementById("ep-dob");
  const g = document.getElementById("ep-gender-input");
  const ct = document.getElementById("ep-city");
  const ht = document.getElementById("ep-hometown");
  const co = document.getElementById("ep-country");
  const b = document.getElementById("ep-bio");
  if (n) ui.editProfileDraft.fullName = n.value;
  if (u) ui.editProfileDraft.username = u.value;
  if (em) ui.editProfileDraft.email = em.value;
  if (dob) ui.editProfileDraft.dateOfBirth = dob.value;
  if (g) ui.editProfileDraft.gender = g.value;
  if (ct) ui.editProfileDraft.city = ct.value;
  if (ht) ui.editProfileDraft.hometown = ht.value;
  if (co) ui.editProfileDraft.country = co.value;
  if (b) ui.editProfileDraft.bio = b.value;
}

function syncAuthDraftsFromDom() {
  const lp = document.getElementById("login-phone");
  if (lp) authDrafts.loginPhone = lp.value;
  const rn = document.getElementById("reg-fullname");
  const ru = document.getElementById("reg-username");
  const re = document.getElementById("reg-email");
  const rd = document.getElementById("reg-dob");
  const rg = document.getElementById("reg-gender-input");
  const rct = document.getElementById("reg-city");
  const rht = document.getElementById("reg-hometown");
  const rco = document.getElementById("reg-country");
  const rp = document.getElementById("reg-phone");
  const ro = document.getElementById("reg-otp");
  const rpw = document.getElementById("reg-password");
  const rcpw = document.getElementById("reg-confirm");
  if (rn) authDrafts.regFullName = rn.value;
  if (ru) authDrafts.regUsername = ru.value;
  if (re) authDrafts.regEmail = re.value;
  if (rd) authDrafts.regDob = rd.value;
  if (rg) authDrafts.regGender = rg.value;
  if (rct) authDrafts.regCity = rct.value;
  if (rht) authDrafts.regHometown = rht.value;
  if (rco) authDrafts.regCountry = rco.value;
  if (rp) authDrafts.regPhone = rp.value;
  if (ro) authDrafts.regOtp = ro.value;
  if (rpw) authDrafts.regPassword = rpw.value;
  if (rcpw) authDrafts.regConfirmPassword = rcpw.value;
  const fp = document.getElementById("forgot-phone");
  const fo = document.getElementById("forgot-otp");
  if (fp) authDrafts.forgotPhone = fp.value;
  if (fo) authDrafts.forgotOtp = fo.value;
}

function sendOtp(rawPhone, purpose, requireExisting) {
  const phone = normalizePhone(rawPhone);
  if (!isValidPhone(phone)) {
    ui.authError = "Enter a valid phone number (e.g. 017XXXXXXXX).";
    render();
    return;
  }
  const existing = store.credentials[phone];
  if (!requireExisting && existing) {
    ui.authError = "Phone number is already registered. Please log in.";
    render();
    return;
  }
  if (requireExisting && !existing) {
    ui.authError = "No account found for that phone number.";
    render();
    return;
  }
  const otpCode = String(Math.floor(100000 + Math.random() * 900000));
  pendingOtps[phone] = { otpCode, purpose };
  if (!requireExisting) {
    authDrafts.regOtpVerified = false;
    authDrafts.regVerifiedPhone = "";
  }
  ui.authError = null;
  ui.smsToast = { phoneNumber: phone, otpCode, purpose };
  render();
}

function recordPostWatch(postId) {
  const user = getActiveUser();
  const post = store.posts.find((p) => p.id === postId);
  if (!user || !post) return;
  post.viewsCount = (post.viewsCount || 0) + 1;
  store.signalsByUser[user.id] = boostSignals(store.signalsByUser[user.id], post, { fromWatch: true });
  persist();
}

function startOrOpenChat(query) {
  const current = getActiveUser();
  const clean = String(query || "").trim();
  if (!current || !clean) return;

  const normHandle = normalizeUsername(clean);
  const matched = Object.values(store.users).find(
    (u) => u.username.toLowerCase() === normHandle || u.fullName.toLowerCase() === clean.toLowerCase()
  );
  const targetId = matched?.id || `ext_${clean.toLowerCase().replace(/\s+/g, "_")}`;
  const targetName = matched?.fullName || clean.replace(/^@/, "");
  const targetHandle = matched?.username || normHandle;

  let existing = store.chats.find(
    (c) => (c.participantIds || []).includes(current.id) && c.participantHandle.toLowerCase() === targetHandle.toLowerCase()
  );

  if (!existing) {
    existing = {
      id: makeId("chat"),
      participantIds: [...new Set([current.id, targetId])],
      participantName: targetId === current.id ? `${current.fullName} (Notes)` : targetName,
      participantHandle: targetHandle,
      participantVerified: !!matched?.isVerified,
      participantAvatarRef: matched?.avatarRef || null,
      lastMessagePreview: ""
    };
    store.chats.unshift(existing);
    store.chatMessages[existing.id] = [];
    persist();
  }

  ui.selectedTab = "MESSAGES";
  syncHashWithTab("MESSAGES");
  ui.activeChatId = existing.id;
  ui.modal = null;
  render();
}

function appendMessage(
  chatId,
  {
    text,
    messageType = "TEXT",
    voiceDurationSec = 0,
    voiceRef = null,
    attachmentRef = null,
    attachmentName = "",
    attachmentMimeType = ""
  }
) {
  const user = getActiveUser();
  const thread = store.chats.find((c) => c.id === chatId);
  if (!user || !thread) return;
  const nowStr = new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
  const msg = {
    id: makeId("msg"),
    senderId: user.id,
    text,
    timestamp: nowStr,
    createdAtMillis: Date.now(),
    messageType,
    voiceDurationSec,
    voiceRef,
    attachmentRef,
    attachmentName,
    attachmentMimeType
  };
  const list = store.chatMessages[chatId] || [];
  store.chatMessages[chatId] = [...list, msg];
  thread.lastMessagePreview = text;
  persist();
}

async function beginVoiceRecording() {
  recordedChunks = [];
  ui.isRecordingVoice = true;
  ui.recordingSeconds = 0;
  ui.isMicHardware = false;

  try {
    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
      recStream = await navigator.mediaDevices.getUserMedia({ audio: true });
      mediaRecorder = new MediaRecorder(recStream);
      mediaRecorder.ondataavailable = (e) => {
        if (e.data && e.data.size > 0) recordedChunks.push(e.data);
      };
      mediaRecorder.start();
      ui.isMicHardware = true;
    }
  } catch {
    ui.isMicHardware = false;
  }

  recTimer = setInterval(() => {
    ui.recordingSeconds += 1;
    render();
  }, 1000);
  render();
}

function cleanupVoiceRecorder() {
  if (recTimer) {
    clearInterval(recTimer);
    recTimer = null;
  }
  if (recStream) {
    recStream.getTracks().forEach((t) => t.stop());
    recStream = null;
  }
  mediaRecorder = null;
}

async function stopAndSendVoice() {
  const chatId = ui.activeChatId;
  const duration = Math.max(1, ui.recordingSeconds);
  let voiceRef = null;

  if (mediaRecorder && mediaRecorder.state !== "inactive") {
    await new Promise((resolve) => {
      mediaRecorder.onstop = resolve;
      mediaRecorder.stop();
    });
    if (recordedChunks.length) {
      const blob = new Blob(recordedChunks, { type: recordedChunks[0].type || "audio/webm" });
      voiceRef = await persistMediaBlob(blob, "voice");
    }
  }
  cleanupVoiceRecorder();
  ui.isRecordingVoice = false;
  ui.isMicHardware = false;

  if (chatId) {
    const label = `Voice message (${formatDurationMmSs(duration)})`;
    appendMessage(chatId, { text: label, messageType: "VOICE", voiceDurationSec: duration, voiceRef });
    const thread = store.chats.find((c) => c.id === chatId);
    pushNotification(getActiveUser()?.id, {
      type: "VOICE_MESSAGE",
      title: "Voice Message Sent",
      message: `Sent ${label} to ${thread?.participantName || "Creator"}`,
      relatedChatId: chatId
    });
  }
  render();
}

function stopVoicePlayback() {
  if (voiceAudioEl) {
    voiceAudioEl.pause();
    voiceAudioEl = null;
  }
  if (voiceFallbackTimer) {
    clearTimeout(voiceFallbackTimer);
    voiceFallbackTimer = null;
  }
  ui.playingVoiceId = null;
}

function toggleVoicePlayback(msgId) {
  if (ui.playingVoiceId === msgId) {
    stopVoicePlayback();
    render();
    return;
  }
  stopVoicePlayback();
  const msgs = store.chatMessages[ui.activeChatId] || [];
  const msg = msgs.find((m) => m.id === msgId);
  if (!msg) return;
  ui.playingVoiceId = msgId;
  const src = resolveMediaSrc(msg.voiceRef);
  if (src) {
    voiceAudioEl = new Audio(src);
    voiceAudioEl.onended = () => {
      ui.playingVoiceId = null;
      render();
    };
    voiceAudioEl.play().catch(() => {});
  } else {
    voiceFallbackTimer = setTimeout(() => {
      ui.playingVoiceId = null;
      render();
    }, Math.min(8000, Math.max(1000, (msg.voiceDurationSec || 2) * 1000)));
  }
  render();
}

async function startCall(isVideoCall) {
  const thread = store.chats.find((c) => c.id === ui.activeChatId);
  if (!thread) return;
  endCall(false);

  ui.activeCall = {
    threadId: thread.id,
    participantName: thread.participantName,
    participantHandle: thread.participantHandle,
    participantVerified: thread.participantVerified,
    participantAvatarRef: thread.participantAvatarRef,
    isVideoCall,
    isConnected: false,
    elapsedSeconds: 0,
    isMuted: false,
    isSpeakerOn: isVideoCall,
    isCameraEnabled: isVideoCall,
    hasCameraStream: false
  };
  render();

  if (isVideoCall && navigator.mediaDevices?.getUserMedia) {
    try {
      callWebcamStream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false });
      if (ui.activeCall) ui.activeCall.hasCameraStream = true;
      render();
    } catch {
      // Fallback to avatar call view gracefully
    }
  }

  callConnectTimer = setTimeout(() => {
    if (!ui.activeCall) return;
    ui.activeCall.isConnected = true;
    render();
    callTickTimer = setInterval(() => {
      if (!ui.activeCall) return;
      ui.activeCall.elapsedSeconds += 1;
      render();
    }, 1000);
  }, 1400);
}

function endCall(logToChat = true) {
  if (callConnectTimer) clearTimeout(callConnectTimer);
  if (callTickTimer) clearInterval(callTickTimer);
  callConnectTimer = null;
  callTickTimer = null;
  if (callWebcamStream) {
    callWebcamStream.getTracks().forEach((t) => t.stop());
    callWebcamStream = null;
  }

  const call = ui.activeCall;
  ui.activeCall = null;
  if (logToChat && call) {
    const durationText = call.isConnected ? formatDurationMmSs(call.elapsedSeconds) : "Cancelled";
    const summary = `${call.isVideoCall ? "Video Call" : "Audio Call"} • ${durationText}`;
    appendMessage(call.threadId, { text: summary, messageType: "CALL", voiceDurationSec: call.elapsedSeconds });
    pushNotification(getActiveUser()?.id, {
      type: "CALL",
      title: call.isVideoCall ? "Video Call Summary" : "Audio Call Summary",
      message: `${call.participantName}: ${summary}`,
      relatedChatId: call.threadId
    });
  }
  render();
}

// --- Global Event Delegation ---
document.addEventListener("input", (e) => {
  if (e.target.id === "home-search-input") {
    ui.searchQuery = e.target.value;
    const u = getActiveUser();
    if (u && ui.searchQuery.trim().length >= 3) {
      store.signalsByUser[u.id] = boostSearchedQuery(store.signalsByUser[u.id], ui.searchQuery);
      persist();
    }
    render("home-search-input");
    return;
  }
  if (e.target.id === "messages-search-input") {
    ui.msgSearchQuery = e.target.value;
    render("messages-search-input");
  }
});

document.addEventListener("click", (e) => {
  if (ui.openMenuPostId && !e.target.closest(".post-menu-wrap")) {
    ui.openMenuPostId = null;
    if (!e.target.closest("[data-action]")) {
      render();
      return;
    }
  }
  const target = e.target.closest("[data-action]");
  if (!target) return;
  const action = target.dataset.action;

  if (action === "enter-vibness") {
    ui.showIntro = false;
    render();
    return;
  }
  if (action === "dismiss-sms") {
    ui.smsToast = null;
    render();
    return;
  }
  if (action === "switch-auth-mode") {
    syncAuthDraftsFromDom();
    ui.authMode = target.dataset.mode;
    ui.authError = null;
    render();
    return;
  }
  if (action === "select-reg-gender") {
    syncAuthDraftsFromDom();
    authDrafts.regGender = target.dataset.gender || "";
    render();
    return;
  }
  if (action === "select-ep-gender" && ui.editProfileDraft) {
    syncEditDraftInputsFromDom();
    ui.editProfileDraft.gender = target.dataset.gender || "";
    render();
    return;
  }
  if (action === "open-analytics") {
    ui.openMenuPostId = null;
    ui.analyticsFilter = "ALL";
    ui.modal = null;
    ui.selectedTab = "ANALYTICS";
    syncHashWithTab("ANALYTICS");
    render();
    return;
  }
  if (action === "analytics-filter") {
    ui.analyticsFilter = target.dataset.filter || "ALL";
    render();
    return;
  }
  if (action === "open-create-story") {
    ui.storyDraft = { text: "", themeIndex: 0, mediaFile: null, mediaPreviewUrl: null };
    ui.modal = "CREATE_STORY";
    render();
    return;
  }
  if (action === "select-story-theme" && ui.storyDraft) {
    const txtEl = document.getElementById("story-text-input");
    if (txtEl) ui.storyDraft.text = txtEl.value;
    ui.storyDraft.themeIndex = Number(target.dataset.index || 0);
    render();
    return;
  }
  if (action === "open-story-viewer") {
    const idx = Number(target.dataset.index || 0);
    if (activeStoriesList()[idx]) {
      ui.activeStoryIndex = idx;
      markStoryViewed(idx);
      startStoryAutoTimer();
      render();
    }
    return;
  }
  if (action === "close-story-viewer") {
    stopStoryAutoTimer();
    ui.activeStoryIndex = null;
    render();
    return;
  }
  if (action === "story-prev") {
    const nextIdx = Math.max(0, (ui.activeStoryIndex || 0) - 1);
    ui.activeStoryIndex = nextIdx;
    markStoryViewed(nextIdx);
    startStoryAutoTimer();
    render();
    return;
  }
  if (action === "story-next") {
    const nextIdx = (ui.activeStoryIndex || 0) + 1;
    if (nextIdx < activeStoriesList().length) {
      ui.activeStoryIndex = nextIdx;
      markStoryViewed(nextIdx);
      startStoryAutoTimer();
    } else {
      stopStoryAutoTimer();
      ui.activeStoryIndex = null;
    }
    render();
    return;
  }
  if (action === "delete-story") {
    const id = target.dataset.storyId;
    store.stories = (store.stories || []).filter((s) => s.id !== id);
    persist();
    stopStoryAutoTimer();
    ui.activeStoryIndex = null;
    showToast("Story deleted");
    render();
    return;
  }
  if (action === "send-register-otp") {
    syncAuthDraftsFromDom();
    sendOtp(authDrafts.regPhone, "Registration", false);
    return;
  }
  if (action === "confirm-reg-otp") {
    syncAuthDraftsFromDom();
    const phone = normalizePhone(authDrafts.regPhone);
    const otp = String(authDrafts.regOtp || "").trim();
    if (!isValidPhone(phone)) {
      ui.authError = "Enter a valid phone number first.";
      render();
      return;
    }
    if (!pendingOtps[phone] || pendingOtps[phone].otpCode !== otp) {
      ui.authError = "Invalid OTP code. Tap Send OTP and enter the 6-digit SMS code.";
      render();
      return;
    }
    authDrafts.regOtpVerified = true;
    authDrafts.regVerifiedPhone = phone;
    ui.authError = null;
    showToast("Phone number verified!");
    render();
    return;
  }
  if (action === "reg-back") {
    syncAuthDraftsFromDom();
    authDrafts.regStep = Math.max(1, Number(authDrafts.regStep || 1) - 1);
    ui.authError = null;
    render();
    return;
  }
  if (action === "reg-next") {
    syncAuthDraftsFromDom();
    const step = Number(authDrafts.regStep || 1);
    if (step === 1) {
      if (String(authDrafts.regFullName || "").trim().length < 2) {
        ui.authError = "Please enter your full name.";
        render();
        return;
      }
      if (normalizeUsername(authDrafts.regUsername).length < 3) {
        ui.authError = "Please choose a valid @username.";
        render();
        return;
      }
      authDrafts.regUsername = normalizeUsername(authDrafts.regUsername);
    } else if (step === 2) {
      const phone = normalizePhone(authDrafts.regPhone);
      if (!isValidPhone(phone)) {
        ui.authError = "Enter a valid phone number.";
        render();
        return;
      }
      if (store.credentials[phone]) {
        ui.authError = "Phone number is already registered. Please log in.";
        render();
        return;
      }
      if (!authDrafts.regOtpVerified || authDrafts.regVerifiedPhone !== phone) {
        const otp = String(authDrafts.regOtp || "").trim();
        if (pendingOtps[phone] && pendingOtps[phone].otpCode === otp) {
          authDrafts.regOtpVerified = true;
          authDrafts.regVerifiedPhone = phone;
        } else {
          ui.authError = "Please tap Send OTP and confirm your 6-digit OTP code.";
          render();
          return;
        }
      }
    } else if (step === 3) {
      if (String(authDrafts.regPassword || "").length < 6) {
        ui.authError = "Password must be at least 6 characters.";
        render();
        return;
      }
      if (authDrafts.regPassword !== authDrafts.regConfirmPassword) {
        ui.authError = "Passwords do not match.";
        render();
        return;
      }
    } else if (step === 4) {
      if (!String(authDrafts.regGender || "").trim()) {
        ui.authError = "Please select your gender.";
        render();
        return;
      }
    } else if (step === 5) {
      if (!String(authDrafts.regDob || "").trim()) {
        ui.authError = "Please select your date of birth.";
        render();
        return;
      }
    } else if (step === 6) {
      if (String(authDrafts.regCity || "").trim().length < 2) {
        ui.authError = "Please enter your current city.";
        render();
        return;
      }
      if (String(authDrafts.regCountry || "").trim().length < 2) {
        ui.authError = "Please enter your country.";
        render();
        return;
      }
    }
    ui.authError = null;
    authDrafts.regStep = Math.min(7, step + 1);
    render();
    return;
  }
  if (action === "send-reset-otp") {
    syncAuthDraftsFromDom();
    sendOtp(authDrafts.forgotPhone, "Password Reset", true);
    return;
  }
  if (action === "copy-username") {
    const handle = target.dataset.username || "";
    if (handle) {
      navigator.clipboard?.writeText(handle).catch(() => {});
      showToast(`Copied ${handle}`);
    }
    return;
  }
  if (action === "clear-msg-search") {
    ui.msgSearchQuery = "";
    render();
    return;
  }
  if (action === "open-settings") {
    ui.settingsMsg = null;
    ui.modal = "SETTINGS";
    render();
    return;
  }
  if (action === "toggle-privacy") {
    const u = getActiveUser();
    if (!u) return;
    u.isPrivateAccount = !u.isPrivateAccount;
    persist();
    showToast(u.isPrivateAccount ? "Account set to Private" : "Account set to Public");
    render();
    return;
  }
  if (action === "toggle-auto-engagement") {
    const u = getActiveUser();
    if (!u) return;
    const current = u.autoEngagementEnabled !== false;
    u.autoEngagementEnabled = !current;
    persist();
    showToast(u.autoEngagementEnabled ? "Auto Engagement (Demo) enabled" : "Auto Engagement (Demo) paused");
    render();
    return;
  }
  if (action === "select-tab") {
    const next = target.dataset.tab;
    ui.selectedTab = next;
    if (next !== "MESSAGES") ui.activeChatId = null;
    syncHashWithTab(next);
    render();
    return;
  }
  if (action === "clear-search") {
    ui.searchQuery = "";
    render();
    return;
  }
  if (action === "select-sort") {
    ui.feedSortMode = target.dataset.sort;
    render();
    return;
  }
  if (action === "select-filter") {
    const f = target.dataset.filter || null;
    ui.selectedFeedFilter = ui.selectedFeedFilter === f ? null : f;
    render();
    return;
  }
  if (action === "tap-tag") {
    const tag = target.dataset.tag || "";
    const u = getActiveUser();
    if (u && tag) {
      store.signalsByUser[u.id] = boostSearchedQuery(store.signalsByUser[u.id], tag);
      persist();
    }
    ui.searchQuery = tag;
    ui.selectedTab = "HOME";
    syncHashWithTab("HOME");
    render();
    return;
  }
  if (action === "open-notifications") {
    ui.modal = "NOTIFICATIONS";
    render();
    return;
  }
  if (action === "mark-all-read") {
    const u = getActiveUser();
    if (u && store.notificationsByUser[u.id]) {
      store.notificationsByUser[u.id].forEach((n) => { n.isRead = true; });
      persist();
    }
    render();
    return;
  }
  if (action === "click-notification") {
    const u = getActiveUser();
    const n = (store.notificationsByUser[u?.id] || []).find((x) => x.id === target.dataset.notifId);
    if (n) {
      n.isRead = true;
      persist();
      ui.modal = null;
      if (n.relatedChatId) {
        ui.selectedTab = "MESSAGES";
        ui.activeChatId = n.relatedChatId;
        syncHashWithTab("MESSAGES");
      } else if (n.relatedPostId) {
        const post = store.posts.find((p) => p.id === n.relatedPostId);
        if (post?.type === "LONG_VIDEO") {
          recordPostWatch(post.id);
          ui.modal = "VIDEO_PLAYER";
          ui.videoPlayerPostId = post.id;
        } else if (post?.type === "REEL") {
          ui.selectedTab = "REELS";
          syncHashWithTab("REELS");
        } else {
          ui.selectedTab = "HOME";
          syncHashWithTab("HOME");
        }
      }
      render();
    }
    return;
  }
  if (action === "open-create-post" || action === "open-create-reel" || action === "open-create-video") {
    const type = action === "open-create-reel" ? "REEL" : action === "open-create-video" ? "LONG_VIDEO" : (target.dataset.type || "TEXT");
    ui.createDraft = defaultCreateDraft(type);
    ui.modal = "CREATE_POST";
    render();
    return;
  }
  if (action === "set-create-type") {
    syncCreateDraftInputsFromDom();
    const t = target.dataset.type;
    ui.createDraft.type = t;
    ui.createDraft.mediaFile = null;
    ui.createDraft.mediaPreviewUrl = null;
    ui.createDraft.duration = t === "REEL" ? "0:30" : t === "LONG_VIDEO" ? "08:45" : "";
    render();
    return;
  }
  if (action === "toggle-suggested-tag") {
    syncCreateDraftInputsFromDom();
    const tag = target.dataset.tag;
    const cur = ui.createDraft.hashtags;
    if (cur.toLowerCase().includes(tag.toLowerCase())) {
      ui.createDraft.hashtags = cur.replace(new RegExp(tag, "ig"), "").replace(/\s+/g, " ").trim();
    } else {
      ui.createDraft.hashtags = cur ? `${cur} ${tag}` : tag;
    }
    render();
    return;
  }
  if (action === "clear-create-media") {
    syncCreateDraftInputsFromDom();
    ui.createDraft.mediaFile = null;
    ui.createDraft.mediaPreviewUrl = null;
    render();
    return;
  }
  if (action === "set-create-audience") {
    syncCreateDraftInputsFromDom();
    ui.createDraft.audience = target.dataset.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC";
    render();
    return;
  }
  if (action === "set-edit-audience") {
    syncEditPostDraftInputsFromDom();
    if (ui.editPostDraft) {
      ui.editPostDraft.audience = target.dataset.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC";
    }
    render();
    return;
  }
  if (action === "toggle-post-menu") {
    const pid = target.dataset.postId;
    ui.openMenuPostId = ui.openMenuPostId === pid ? null : pid;
    render();
    return;
  }
  if (action === "toggle-follow") {
    const u = getActiveUser();
    const targetUid = target.dataset.userId;
    if (!u || !targetUid || targetUid === u.id) return;
    u.followingUserIds = Array.isArray(u.followingUserIds) ? u.followingUserIds : [];
    const targetUser = store.users[targetUid];
    const wasFollowing = u.followingUserIds.includes(targetUid);
    if (wasFollowing) {
      u.followingUserIds = u.followingUserIds.filter((id) => id !== targetUid);
      u.followingCount = Math.max(0, (u.followingCount || 1) - 1);
      if (targetUser) targetUser.followersCount = Math.max(0, (targetUser.followersCount || 1) - 1);
      showToast(`Unfollowed ${targetUser?.fullName || "creator"}`);
    } else {
      u.followingUserIds = [...u.followingUserIds, targetUid];
      u.followingCount = (u.followingCount || 0) + 1;
      if (targetUser) targetUser.followersCount = (targetUser.followersCount || 0) + 1;
      showToast(`Following ${targetUser?.fullName || "creator"}`);
    }
    ui.openMenuPostId = null;
    persist();
    render();
    return;
  }
  if (action === "open-edit-post") {
    const u = getActiveUser();
    const post = store.posts.find((p) => p.id === target.dataset.postId);
    if (!u || !post || post.creator?.id !== u.id) return;
    ui.openMenuPostId = null;
    ui.editPostDraft = {
      postId: post.id,
      title: post.title || "",
      caption: post.caption || "",
      audience: post.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC",
      keywords: (post.keywords || []).join(", "),
      hashtags: (post.hashtags || []).join(" ")
    };
    ui.modal = "EDIT_POST";
    render();
    return;
  }
  if (action === "copy-post-link") {
    const postId = target.dataset.postId;
    ui.openMenuPostId = null;
    copyTextSafe(buildPostLink(postId));
    showToast("Post link copied!");
    render();
    return;
  }
  if (action === "close-modal") {
    ui.modal = null;
    ui.promotionDraft = null;
    ui.verificationDraft = null;
    ui.editPostDraft = null;
    ui.sharePostId = null;
    render();
    return;
  }
  if (action === "close-modal-backdrop" && e.target.classList.contains("modal-backdrop")) {
    ui.modal = null;
    ui.promotionDraft = null;
    ui.verificationDraft = null;
    ui.editPostDraft = null;
    ui.sharePostId = null;
    render();
    return;
  }
  if (action === "toggle-like") {
    const u = getActiveUser();
    const post = store.posts.find((p) => p.id === target.dataset.postId);
    if (!u || !post) return;
    const liked = (post.likedByUserIds || []).includes(u.id);
    if (liked) {
      post.likedByUserIds = post.likedByUserIds.filter((id) => id !== u.id);
    } else {
      post.likedByUserIds = [...(post.likedByUserIds || []), u.id];
      store.signalsByUser[u.id] = boostSignals(store.signalsByUser[u.id], post, { fromLike: true });
      pushNotification(u.id, {
        type: "LIKE",
        title: "Post Liked",
        message: `Liked "${(post.title || post.caption).slice(0, 36)}" — your For You ranking updated.`,
        relatedPostId: post.id
      });
    }
    persist();
    render();
    return;
  }
  if (action === "open-comments") {
    ui.openMenuPostId = null;
    ui.commentPostId = target.dataset.postId;
    ui.modal = "COMMENTS";
    render();
    return;
  }
  if (action === "open-share-sheet" || action === "share-post") {
    ui.openMenuPostId = null;
    ui.sharePostId = target.dataset.postId;
    ui.modal = "SHARE_POST";
    render();
    return;
  }
  if (action === "share-copy-link") {
    const u = getActiveUser();
    const post = store.posts.find((p) => p.id === target.dataset.postId);
    if (!u || !post) return;
    post.sharesCount = (post.sharesCount || 0) + 1;
    store.signalsByUser[u.id] = boostSignals(store.signalsByUser[u.id], post, { fromShareOrComment: true });
    pushNotification(u.id, {
      type: "SHARE",
      title: "Post Shared",
      message: `Copied link for "${(post.title || post.caption).slice(0, 36)}"`,
      relatedPostId: post.id
    });
    copyTextSafe(buildPostLink(post.id));
    persist();
    ui.modal = null;
    ui.sharePostId = null;
    showToast("Post link copied & shared!");
    render();
    return;
  }
  if (action === "share-native") {
    const u = getActiveUser();
    const post = store.posts.find((p) => p.id === target.dataset.postId);
    if (!u || !post) return;
    const url = buildPostLink(post.id);
    const shareText = [post.title, post.caption].filter(Boolean).join(" — ") || "Check out this post on Vibness";
    post.sharesCount = (post.sharesCount || 0) + 1;
    store.signalsByUser[u.id] = boostSignals(store.signalsByUser[u.id], post, { fromShareOrComment: true });
    persist();
    ui.modal = null;
    ui.sharePostId = null;
    if (navigator.share) {
      navigator.share({ title: "Vibness Post", text: shareText, url }).catch(() => {
        copyTextSafe(url);
        showToast("Link copied to clipboard!");
      });
    } else {
      copyTextSafe(url);
      showToast("Link copied — share it in any app!");
    }
    render();
    return;
  }
  if (action === "share-repost") {
    const u = getActiveUser();
    const orig = store.posts.find((p) => p.id === target.dataset.postId);
    if (!u || !orig) return;
    orig.sharesCount = (orig.sharesCount || 0) + 1;
    store.signalsByUser[u.id] = boostSignals(store.signalsByUser[u.id], orig, { fromShareOrComment: true });
    const repost = {
      id: makeId("post"),
      creator: {
        id: u.id,
        fullName: u.fullName,
        username: u.username,
        isVerified: !!u.isVerified,
        avatarRef: u.avatarRef || null
      },
      type: orig.type,
      title: orig.title ? `Repost: ${orig.title}` : `Shared from ${orig.creator?.fullName || "Vibness"}`,
      caption: orig.caption || "",
      keywords: Array.isArray(orig.keywords) ? [...orig.keywords] : [],
      hashtags: Array.isArray(orig.hashtags) ? [...orig.hashtags] : [],
      durationText: orig.durationText || "",
      mediaRef: orig.mediaRef || null,
      audience: "PUBLIC",
      createdAt: "Just now",
      createdAtMillis: Date.now(),
      likedByUserIds: [],
      comments: [],
      sharesCount: 0,
      viewsCount: 1,
      promotionInfo: null
    };
    store.posts.unshift(repost);
    pushNotification(u.id, {
      type: "SHARE",
      title: "Reposted to Feed",
      message: `You shared "${(orig.title || orig.caption).slice(0, 36)}" to your feed.`,
      relatedPostId: repost.id
    });
    persist();
    ui.modal = null;
    ui.sharePostId = null;
    showToast("Shared to your Vibness feed!");
    render();
    return;
  }
  if (action === "delete-post") {
    const id = target.dataset.postId;
    ui.openMenuPostId = null;
    store.posts = store.posts.filter((p) => p.id !== id);
    if (ui.videoPlayerPostId === id) ui.modal = null;
    persist();
    showToast("Post deleted");
    render();
    return;
  }
  if (action === "open-reel-from-feed") {
    recordPostWatch(target.dataset.postId);
    ui.selectedTab = "REELS";
    syncHashWithTab("REELS");
    render();
    return;
  }
  if (action === "toggle-reel-play") {
    const id = target.dataset.postId;
    ui.pausedReels[id] = !ui.pausedReels[id];
    const video = document.querySelector(`video[data-reel-video="${id}"]`);
    if (video) {
      if (ui.pausedReels[id]) video.pause();
      else {
        video.volume = 1.0;
        video.muted = !!ui.reelsMuted;
        video.play().catch(() => {});
      }
    }
    render();
    return;
  }
  if (action === "toggle-reel-mute") {
    ui.reelsMuted = !ui.reelsMuted;
    document.querySelectorAll("video.reel-video-bg").forEach((v) => {
      v.muted = !!ui.reelsMuted;
      v.volume = 1.0;
    });
    const activeId = target.dataset.postId;
    if (!ui.reelsMuted && activeId && !ui.pausedReels[activeId]) {
      const activeVideo = document.querySelector(`video[data-reel-video="${activeId}"]`);
      if (activeVideo) activeVideo.play().catch(() => {});
    }
    render();
    return;
  }
  if (action === "open-video-player") {
    const id = target.dataset.postId;
    recordPostWatch(id);
    ui.videoPlayerPostId = id;
    ui.modal = "VIDEO_PLAYER";
    render();
    return;
  }
  if (action === "open-promote") {
    const post = store.posts.find((p) => p.id === target.dataset.postId);
    if (!post) return;
    ui.openMenuPostId = null;
    ui.promotionDraft = { post, durationDays: 5, budgetBdt: 500, selectedMethod: null, submittedInfo: null };
    ui.modal = "PROMOTE";
    render();
    return;
  }
  if (action === "select-promo-wallet" && ui.promotionDraft) {
    ui.promotionDraft.selectedMethod = target.dataset.method;
    render();
    return;
  }
  if (action === "promo-back-setup" && ui.promotionDraft) {
    ui.promotionDraft.selectedMethod = null;
    render();
    return;
  }
  if (action === "copy-send-money") {
    navigator.clipboard?.writeText(VIBNESS_SEND_MONEY_NUMBER).catch(() => {});
    showToast(`Copied ${VIBNESS_SEND_MONEY_NUMBER} to clipboard`);
    return;
  }
  if (action === "open-new-chat") {
    ui.modal = "NEW_CHAT";
    render();
    return;
  }
  if (action === "start-chat-direct") {
    ui.openMenuPostId = null;
    startOrOpenChat(target.dataset.query);
    return;
  }
  if (action === "open-chat") {
    ui.activeChatId = target.dataset.chatId;
    render();
    return;
  }
  if (action === "close-chat") {
    cleanupVoiceRecorder();
    stopVoicePlayback();
    ui.isRecordingVoice = false;
    ui.activeChatId = null;
    render();
    return;
  }
  if (action === "start-voice") {
    beginVoiceRecording();
    return;
  }
  if (action === "cancel-voice") {
    cleanupVoiceRecorder();
    ui.isRecordingVoice = false;
    render();
    return;
  }
  if (action === "stop-send-voice") {
    stopAndSendVoice();
    return;
  }
  if (action === "toggle-voice-play") {
    toggleVoicePlayback(target.dataset.msgId);
    return;
  }
  if (action === "start-call") {
    startCall(target.dataset.video === "true");
    return;
  }
  if (action === "call-toggle-mute" && ui.activeCall) {
    ui.activeCall.isMuted = !ui.activeCall.isMuted;
    render();
    return;
  }
  if (action === "call-toggle-speaker" && ui.activeCall) {
    ui.activeCall.isSpeakerOn = !ui.activeCall.isSpeakerOn;
    render();
    return;
  }
  if (action === "call-toggle-camera" && ui.activeCall) {
    ui.activeCall.isCameraEnabled = !ui.activeCall.isCameraEnabled;
    render();
    return;
  }
  if (action === "end-call") {
    endCall(true);
    return;
  }
  if (action === "select-profile-tab") {
    ui.profileTab = Number(target.dataset.index || 0);
    render();
    return;
  }
  if (action === "open-edit-profile") {
    const u = getActiveUser();
    if (!u) return;
    ui.editProfileDraft = {
      fullName: u.fullName,
      username: u.username,
      email: u.email || "",
      dateOfBirth: u.dateOfBirth || "",
      gender: u.gender || "",
      city: u.city || "",
      hometown: u.hometown || "",
      country: u.country || "",
      bio: u.bio || "",
      isVerified: !!u.isVerified,
      avatarRef: u.avatarRef || null,
      bannerRef: u.coverBannerRef || null,
      avatarFile: null,
      bannerFile: null,
      avatarPreviewUrl: null,
      bannerPreviewUrl: null
    };
    ui.modal = "EDIT_PROFILE";
    render();
    return;
  }
  if (action === "reset-edit-avatar" && ui.editProfileDraft) {
    syncEditDraftInputsFromDom();
    ui.editProfileDraft.avatarRef = null;
    ui.editProfileDraft.avatarFile = null;
    ui.editProfileDraft.avatarPreviewUrl = null;
    render();
    return;
  }
  if (action === "open-verification-payment") {
    syncEditDraftInputsFromDom();
    ui.verificationDraft = { selectedMethod: null, submittedInfo: null };
    ui.modal = "VERIFY_PAYMENT";
    render();
    return;
  }
  if (action === "select-verify-wallet" && ui.verificationDraft) {
    ui.verificationDraft.selectedMethod = target.dataset.method;
    render();
    return;
  }
  if (action === "verify-back-picker" && ui.verificationDraft) {
    ui.verificationDraft.selectedMethod = null;
    render();
    return;
  }
  if (action === "logout") {
    store.activeUid = null;
    persist();
    ui.authMode = "LOGIN";
    ui.authError = null;
    ui.smsToast = null;
    ui.modal = null;
    ui.settingsMsg = null;
    ui.activeChatId = null;
    authDrafts.regPassword = "";
    authDrafts.regConfirmPassword = "";
    showToast("Logged out");
    render();
  }
});

document.addEventListener("submit", async (e) => {
  const form = e.target;
  const type = form.dataset.form;
  if (!type) return;
  e.preventDefault();
  const fd = new FormData(form);

  if (type === "login") {
    const phone = normalizePhone(fd.get("phone"));
    const password = String(fd.get("password") || "");
    authDrafts.loginPhone = phone;
    if (!isValidPhone(phone) || !password) {
      ui.authError = "Enter your registered phone number and password.";
      render();
      return;
    }
    const cred = store.credentials[phone];
    const hash = await hashPassword(password);
    if (!cred || cred.passwordHash !== hash) {
      ui.authError = "Incorrect phone number or password.";
      render();
      return;
    }
    store.activeUid = cred.uid;
    persist();
    ui.authError = null;
    ui.smsToast = null;
    const u = getActiveUser();
    showToast(`Welcome back, ${u?.fullName || "Creator"}!`);
    syncHashWithTab(ui.selectedTab);
    render();
    return;
  }

  if (type === "register") {
    syncAuthDraftsFromDom();
    const fullName = String(fd.get("fullName") || authDrafts.regFullName || "").trim();
    const username = normalizeUsername(fd.get("username") || authDrafts.regUsername);
    const email = String(fd.get("email") || authDrafts.regEmail || "").trim();
    const dateOfBirth = String(fd.get("dateOfBirth") || authDrafts.regDob || "").trim();
    const gender = String(fd.get("gender") || authDrafts.regGender || "").trim();
    const city = String(fd.get("city") || authDrafts.regCity || "").trim();
    const hometown = String(fd.get("hometown") || authDrafts.regHometown || "").trim();
    const country = String(fd.get("country") || authDrafts.regCountry || "").trim();
    const phone = normalizePhone(fd.get("phone") || authDrafts.regPhone);
    const otp = String(fd.get("otp") || authDrafts.regOtp || "").trim();
    const pw = String(fd.get("password") || authDrafts.regPassword || "");
    const cpw = String(fd.get("confirmPassword") || authDrafts.regConfirmPassword || "");
    Object.assign(authDrafts, {
      regFullName: fullName,
      regUsername: username,
      regEmail: email,
      regDob: dateOfBirth,
      regGender: gender,
      regCity: city,
      regHometown: hometown,
      regCountry: country,
      regPhone: phone,
      regOtp: otp
    });

    if (!fullName) { authDrafts.regStep = 1; ui.authError = "Please enter your full name."; render(); return; }
    if (username.length < 3) { authDrafts.regStep = 1; ui.authError = "Please choose a valid @username."; render(); return; }
    if (!isValidPhone(phone)) { authDrafts.regStep = 2; ui.authError = "Enter a valid phone number."; render(); return; }
    if (store.credentials[phone]) { authDrafts.regStep = 2; ui.authError = "Phone number is already registered. Please log in."; render(); return; }
    const otpOk = (authDrafts.regOtpVerified && authDrafts.regVerifiedPhone === phone) ||
      (pendingOtps[phone] && pendingOtps[phone].otpCode === otp);
    if (!otpOk) {
      authDrafts.regStep = 2;
      ui.authError = "Invalid OTP code. Tap Send OTP and enter the 6-digit SMS code.";
      render();
      return;
    }
    if (pw.length < 6) { authDrafts.regStep = 3; ui.authError = "Password must be at least 6 characters."; render(); return; }
    if (pw !== cpw) { authDrafts.regStep = 3; ui.authError = "Passwords do not match."; render(); return; }
    if (!gender) { authDrafts.regStep = 4; ui.authError = "Please select your gender."; render(); return; }
    if (!dateOfBirth) { authDrafts.regStep = 5; ui.authError = "Please select your date of birth."; render(); return; }
    if (!city || !country) { authDrafts.regStep = 6; ui.authError = "Please enter your city and country."; render(); return; }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { authDrafts.regStep = 7; ui.authError = "Please enter a valid email address."; render(); return; }

    delete pendingOtps[phone];
    const uid = makeId("user");
    const passwordHash = await hashPassword(pw);
    const newUser = {
      id: uid,
      fullName,
      username,
      phoneNumber: phone,
      email,
      dateOfBirth,
      gender,
      city,
      hometown,
      country,
      isPrivateAccount: false,
      autoEngagementEnabled: true,
      bio: "",
      isVerified: false,
      isPhoneVerified: true,
      avatarRef: null,
      coverBannerRef: null,
      createdAt: new Date().toISOString(),
      followersCount: 0,
      followingCount: 0,
      followingUserIds: []
    };
    newUser.isVerified = computeProfileCompletion(newUser).isComplete;
    store.users[uid] = newUser;
    store.credentials[phone] = { uid, fullName, username, phoneNumber: phone, email, dateOfBirth, gender, city, hometown, country, passwordHash };
    store.signalsByUser[uid] = emptySignals();
    store.activeUid = uid;
    pushNotification(uid, {
      type: "SYSTEM",
      title: "Welcome to Vibness",
      message: `Your account (${username}) is ready! Add Bio, Profile Photo & Cover Banner to auto-unlock your Blue Verified Badge.`
    });
    persist();
    Object.assign(authDrafts, {
      regStep: 1,
      regOtpVerified: false,
      regVerifiedPhone: "",
      regPassword: "",
      regConfirmPassword: ""
    });
    ui.authError = null;
    ui.smsToast = null;
    ui.selectedTab = "HOME";
    syncHashWithTab("HOME");
    showToast(`Welcome to Vibness, ${fullName}!`);
    render();
    return;
  }

  if (type === "change-password") {
    const u = getActiveUser();
    if (!u) return;
    const curPw = String(fd.get("currentPassword") || "");
    const newPw = String(fd.get("newPassword") || "");
    const confPw = String(fd.get("confirmNewPassword") || "");
    const cred = store.credentials[u.phoneNumber];
    if (!cred) {
      ui.settingsMsg = { error: true, text: "Account credentials not found." };
      render();
      return;
    }
    const curHash = await hashPassword(curPw);
    if (cred.passwordHash !== curHash) {
      ui.settingsMsg = { error: true, text: "Current password is incorrect." };
      render();
      return;
    }
    if (newPw.length < 6) {
      ui.settingsMsg = { error: true, text: "New password must be at least 6 characters." };
      render();
      return;
    }
    if (newPw !== confPw) {
      ui.settingsMsg = { error: true, text: "New passwords do not match." };
      render();
      return;
    }
    if (newPw === curPw) {
      ui.settingsMsg = { error: true, text: "New password must be different from your current password." };
      render();
      return;
    }
    cred.passwordHash = await hashPassword(newPw);
    persist();
    ui.settingsMsg = { error: false, text: "Password updated successfully!" };
    showToast("Password changed!");
    render();
    return;
  }

  if (type === "forgot") {
    const phone = normalizePhone(fd.get("phone"));
    const otp = String(fd.get("otp") || "").trim();
    const npw = String(fd.get("newPassword") || "");
    const cnpw = String(fd.get("confirmNewPassword") || "");
    Object.assign(authDrafts, { forgotPhone: phone, forgotOtp: otp });

    if (!isValidPhone(phone) || !store.credentials[phone]) {
      ui.authError = "No account registered for that phone number.";
      render();
      return;
    }
    if (!pendingOtps[phone] || pendingOtps[phone].otpCode !== otp) {
      ui.authError = "Invalid recovery OTP code.";
      render();
      return;
    }
    if (npw.length < 6) { ui.authError = "New password must be at least 6 characters."; render(); return; }
    if (npw !== cnpw) { ui.authError = "New passwords do not match."; render(); return; }

    delete pendingOtps[phone];
    store.credentials[phone].passwordHash = await hashPassword(npw);
    persist();
    authDrafts.loginPhone = phone;
    ui.authMode = "LOGIN";
    ui.authError = null;
    ui.smsToast = null;
    showToast("Password updated! Please log in.");
    render();
    return;
  }

  if (type === "create-story") {
    const u = getActiveUser();
    if (!u || !ui.storyDraft) return;
    const text = String(fd.get("storyText") || "").trim();
    if (!text && !ui.storyDraft.mediaFile) {
      showToast("Add story text or a photo first.");
      return;
    }
    let mediaRef = null;
    if (ui.storyDraft.mediaFile) {
      mediaRef = await persistMediaBlob(ui.storyDraft.mediaFile, "story");
    }
    const now = Date.now();
    store.stories = store.stories || [];
    store.stories.unshift({
      id: makeId("story"),
      creatorId: u.id,
      creatorName: u.fullName,
      creatorHandle: u.username,
      creatorVerified: !!u.isVerified,
      creatorAvatarRef: u.avatarRef || null,
      text,
      mediaRef,
      themeIndex: ui.storyDraft.themeIndex || 0,
      createdAt: "Just now",
      createdAtMillis: now,
      expiresAtMillis: now + 24 * 60 * 60 * 1000,
      viewerIds: [u.id]
    });
    pushNotification(u.id, {
      type: "SYSTEM",
      title: "Story Shared",
      message: "Your 24-hour story is now live!"
    });
    persist();
    ui.modal = null;
    ui.storyDraft = null;
    showToast("Story shared!");
    render();
    return;
  }

  if (type === "create-post") {
    const u = getActiveUser();
    if (!u) return;
    const title = String(fd.get("title") || "").trim();
    const caption = String(fd.get("caption") || "").trim();
    const keywords = parseKeywords(fd.get("keywords"));
    const hashtags = parseHashtags(fd.get("hashtags"));
    const durationText = String(fd.get("duration") || "").trim() || (ui.createDraft.type === "REEL" ? "0:30" : ui.createDraft.type === "LONG_VIDEO" ? "08:45" : "");
    if (!title && !caption && !ui.createDraft.mediaFile) return;

    let mediaRef = null;
    if (ui.createDraft.mediaFile) {
      mediaRef = await persistMediaBlob(ui.createDraft.mediaFile, "post");
    }

    const post = {
      id: makeId("post"),
      creator: {
        id: u.id,
        fullName: u.fullName,
        username: u.username,
        isVerified: !!u.isVerified,
        avatarRef: u.avatarRef || null
      },
      type: ui.createDraft.type,
      title,
      caption,
      keywords,
      hashtags,
      durationText: ui.createDraft.type === "REEL" || ui.createDraft.type === "LONG_VIDEO" ? durationText : "",
      mediaRef,
      audience: ui.createDraft.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC",
      createdAt: "Just now",
      createdAtMillis: Date.now(),
      likedByUserIds: [],
      comments: [],
      sharesCount: 0,
      viewsCount: 1,
      promotionInfo: null
    };
    store.posts.unshift(post);
    persist();
    ui.modal = null;
    showToast(`${CONTENT_TYPES.find((c) => c.id === post.type)?.label || "Post"} published!`);
    render();
    return;
  }

  if (type === "edit-post" && ui.editPostDraft) {
    const u = getActiveUser();
    const post = store.posts.find((p) => p.id === ui.editPostDraft.postId);
    if (!u || !post || post.creator?.id !== u.id) return;
    const title = String(fd.get("title") || "").trim();
    const caption = String(fd.get("caption") || "").trim();
    const keywords = parseKeywords(fd.get("keywords"));
    const hashtags = parseHashtags(fd.get("hashtags"));
    post.title = title;
    post.caption = caption;
    post.audience = ui.editPostDraft.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC";
    post.keywords = keywords;
    post.hashtags = hashtags;
    persist();
    ui.modal = null;
    ui.editPostDraft = null;
    showToast("Post updated!");
    render();
    return;
  }

  if (type === "edit-profile") {
    const u = getActiveUser();
    const d = ui.editProfileDraft;
    if (!u || !d) return;
    syncEditDraftInputsFromDom();
    const cleanName = d.fullName.trim() || u.fullName;
    const cleanHandle = normalizeUsername(d.username || u.username) || u.username;
    const cleanEmail = String(d.email || "").trim();
    const cleanDob = String(d.dateOfBirth || "").trim();
    const cleanGender = String(d.gender || "").trim();
    const cleanCity = String(d.city || "").trim();
    const cleanHometown = String(d.hometown || "").trim();
    const cleanCountry = String(d.country || "").trim();
    const cleanBio = d.bio.trim();

    let avatarRef = d.avatarRef;
    let bannerRef = d.bannerRef;
    if (d.avatarFile) avatarRef = await persistMediaBlob(d.avatarFile, `avatar_${u.id}`);
    if (d.bannerFile) bannerRef = await persistMediaBlob(d.bannerFile, `banner_${u.id}`);

    const wasVerified = !!u.isVerified;
    u.fullName = cleanName;
    u.username = cleanHandle;
    u.email = cleanEmail;
    u.dateOfBirth = cleanDob;
    u.gender = cleanGender;
    u.city = cleanCity;
    u.hometown = cleanHometown;
    u.country = cleanCountry;
    u.bio = cleanBio;
    u.avatarRef = avatarRef;
    u.coverBannerRef = bannerRef;

    const completion = computeProfileCompletion(u);
    u.isVerified = wasVerified || !!store.verificationByUser[u.id] || completion.isComplete;

    if (store.credentials[u.phoneNumber]) {
      store.credentials[u.phoneNumber].fullName = cleanName;
      store.credentials[u.phoneNumber].username = cleanHandle;
      store.credentials[u.phoneNumber].email = cleanEmail;
      store.credentials[u.phoneNumber].dateOfBirth = cleanDob;
      store.credentials[u.phoneNumber].gender = cleanGender;
      store.credentials[u.phoneNumber].city = cleanCity;
      store.credentials[u.phoneNumber].hometown = cleanHometown;
      store.credentials[u.phoneNumber].country = cleanCountry;
    }
    store.posts.forEach((p) => {
      if (p.creator.id === u.id) {
        p.creator.fullName = cleanName;
        p.creator.username = cleanHandle;
        p.creator.isVerified = u.isVerified;
        p.creator.avatarRef = avatarRef;
      }
    });
    (store.stories || []).forEach((s) => {
      if (s.creatorId === u.id) {
        s.creatorName = cleanName;
        s.creatorHandle = cleanHandle;
        s.creatorVerified = u.isVerified;
        s.creatorAvatarRef = avatarRef;
      }
    });
    if (u.isVerified && !wasVerified) {
      pushNotification(u.id, {
        type: "VERIFIED",
        title: "Blue Verified Badge Unlocked!",
        message: `Congratulations ${cleanName}! Your profile setup is 100% complete and your blue verified badge is now active.`
      });
      showToast("Profile 100% complete — Blue Verified Badge unlocked!");
    } else {
      showToast("Profile updated!");
    }
    persist();
    ui.modal = null;
    render();
    return;
  }

  if (type === "add-comment") {
    const u = getActiveUser();
    const post = store.posts.find((p) => p.id === ui.commentPostId);
    const text = String(fd.get("comment") || "").trim();
    if (!u || !post || !text) return;
    post.comments.push({
      id: makeId("cmt"),
      authorId: u.id,
      authorName: u.fullName,
      authorHandle: u.username,
      isVerified: !!u.isVerified,
      text,
      timestamp: "Just now"
    });
    store.signalsByUser[u.id] = boostSignals(store.signalsByUser[u.id], post, { fromShareOrComment: true });
    pushNotification(u.id, {
      type: "COMMENT",
      title: "New Comment Posted",
      message: `${u.fullName}: "${text}"`,
      relatedPostId: post.id
    });
    persist();
    render();
    return;
  }

  if (type === "new-chat") {
    startOrOpenChat(fd.get("recipient"));
    return;
  }

  if (type === "send-message") {
    const text = String(fd.get("message") || "").trim();
    if (ui.activeChatId && text) {
      appendMessage(ui.activeChatId, { text, messageType: "TEXT" });
      render("chat-message-input");
    }
    return;
  }

  if (type === "submit-promo-payment" && ui.promotionDraft) {
    const u = getActiveUser();
    const senderPhone = normalizePhone(fd.get("senderPhone"));
    const trxId = String(fd.get("trxId") || "").trim().toUpperCase();
    if (!isValidPhone(senderPhone) || trxId.length < 4) {
      showToast("Enter a valid sender phone (10–13 digits) and TrxID (4+ chars).");
      return;
    }
    const info = {
      postId: ui.promotionDraft.post.id,
      durationDays: ui.promotionDraft.durationDays,
      budgetBdt: ui.promotionDraft.budgetBdt,
      estimatedReach: estimateReachRange(ui.promotionDraft.budgetBdt, ui.promotionDraft.durationDays),
      paymentMethod: ui.promotionDraft.selectedMethod,
      receiverNumber: VIBNESS_SEND_MONEY_NUMBER,
      senderPhoneNumber: senderPhone,
      transactionId: trxId,
      statusLabel: "Promoted (Pending Verification / Active)",
      submittedAt: "Just now"
    };
    const post = store.posts.find((p) => p.id === info.postId);
    if (post) post.promotionInfo = info;
    if (u) {
      store.promotionsByUser[u.id] = [info, ...(store.promotionsByUser[u.id] || [])];
      pushNotification(u.id, {
        type: "PROMOTION",
        title: "Post Promotion Submitted",
        message: `৳${info.budgetBdt} via ${info.paymentMethod} (TrxID: ${trxId}) • Reach ${info.estimatedReach}`,
        relatedPostId: info.postId
      });
    }
    ui.promotionDraft.submittedInfo = info;
    persist();
    showToast(`Promotion submitted (TrxID: ${trxId})`);
    render();
    return;
  }

  if (type === "submit-verify-payment" && ui.verificationDraft) {
    const u = getActiveUser();
    const senderPhone = normalizePhone(fd.get("senderPhone"));
    const trxId = String(fd.get("trxId") || "").trim().toUpperCase();
    if (!u || !isValidPhone(senderPhone) || trxId.length < 4) {
      showToast("Enter a valid sender phone (10–13 digits) and TrxID (4+ chars).");
      return;
    }
    const info = {
      userId: u.id,
      feeBdt: VERIFIED_BADGE_FEE_BDT,
      paymentMethod: ui.verificationDraft.selectedMethod,
      receiverNumber: VIBNESS_SEND_MONEY_NUMBER,
      senderPhoneNumber: senderPhone,
      transactionId: trxId,
      statusLabel: "Verified Badge Active",
      submittedAt: "Just now"
    };
    u.isVerified = true;
    store.posts.forEach((p) => {
      if (p.creator.id === u.id) p.creator.isVerified = true;
    });
    store.verificationByUser[u.id] = info;
    ui.verificationDraft.submittedInfo = info;
    pushNotification(u.id, {
      type: "VERIFIED",
      title: "Verified Badge Unlocked",
      message: `Payment verified via ${info.paymentMethod} (TrxID: ${trxId}).`
    });
    persist();
    showToast("Verified Badge activated!");
    render();
  }
});

window.addEventListener("hashchange", () => {
  const next = tabFromHash(window.location.hash);
  if (ui.selectedTab !== next) {
    ui.selectedTab = next;
    render();
  }
});

async function bootstrap() {
  const refs = [];
  Object.values(store.users).forEach((u) => {
    if (u.avatarRef) refs.push(u.avatarRef);
    if (u.coverBannerRef) refs.push(u.coverBannerRef);
  });
  store.posts.forEach((p) => {
    if (p.mediaRef) refs.push(p.mediaRef);
    if (p.creator?.avatarRef) refs.push(p.creator.avatarRef);
  });
  (store.stories || []).forEach((s) => {
    if (s.mediaRef) refs.push(s.mediaRef);
    if (s.creatorAvatarRef) refs.push(s.creatorAvatarRef);
  });
  Object.values(store.chatMessages).forEach((list) => {
    list.forEach((m) => {
      if (m.voiceRef) refs.push(m.voiceRef);
      if (m.attachmentRef) refs.push(m.attachmentRef);
    });
  });

  render();
  const hydrated = await hydrateMediaRefs(refs);
  if (hydrated && !ui.showIntro) render();

  setTimeout(() => {
    if (ui.showIntro) {
      ui.showIntro = false;
      render();
    }
  }, 3000);

  const demoComments = [
    "Nice post!",
    "Love this vibe 🔥",
    "Great content, keep going!",
    "Really enjoyed this 👏",
    "Awesome update!"
  ];
  const demoNames = [
    { name: "Tanvir Ahmed", handle: "@tanvir.demo" },
    { name: "Nusrat Jahan", handle: "@nusrat.demo" },
    { name: "Rafiul Islam", handle: "@rafiul.demo" },
    { name: "Sadia Karim", handle: "@sadia.demo" }
  ];

  setInterval(() => {
    const u = getActiveUser();
    if (!u || u.autoEngagementEnabled === false) return;
    const myPosts = store.posts.filter((p) => p.creator?.id === u.id);
    if (!myPosts.length) return;

    const target = myPosts[Math.floor(Math.random() * myPosts.length)];
    target.viewsCount = (target.viewsCount || 1) + (1 + Math.floor(Math.random() * 3));

    if (Math.random() < 0.30) {
      const simId = `sim_viewer_${Math.floor(1000 + Math.random() * 9000)}`;
      target.likedByUserIds = Array.isArray(target.likedByUserIds) ? target.likedByUserIds : [];
      if (!target.likedByUserIds.includes(simId)) target.likedByUserIds.push(simId);
    }

    if (Math.random() < 0.10 && (target.comments || []).length < 8) {
      const author = demoNames[Math.floor(Math.random() * demoNames.length)];
      target.comments = Array.isArray(target.comments) ? target.comments : [];
      target.comments.push({
        id: makeId("sim_cmt"),
        authorId: `sim_${author.handle}`,
        authorName: author.name,
        authorHandle: author.handle,
        isVerified: false,
        text: demoComments[Math.floor(Math.random() * demoComments.length)],
        timestamp: "Just now"
      });
    }

    const followerChance = 0.04 + Math.min(10, myPosts.length) * 0.008;
    if (Math.random() < followerChance) {
      u.followersCount = (u.followersCount || 0) + 1;
    }

    persist();

    const tag = document.activeElement?.tagName;
    const isTyping = tag === "INPUT" || tag === "TEXTAREA";
    if (!ui.showIntro && !ui.activeCall && ui.activeStoryIndex === null && !isTyping && (!ui.modal || ui.modal === "ANALYTICS")) {
      render();
    }
  }, 8000);
}

bootstrap();
