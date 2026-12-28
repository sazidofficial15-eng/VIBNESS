import { icon } from "./icons.js";
import {
  CONTENT_TYPES,
  FEED_SORT_MODES,
  estimateReachRange,
  formatCompactCount,
  formatDurationMmSs,
  rankPosts,
  recommendedNextVideos
} from "./recommendation.js";
import {
  PAYMENT_METHODS,
  VERIFIED_BADGE_FEE_BDT,
  VIBNESS_APK_DOWNLOAD_URL,
  VIBNESS_SEND_MONEY_NUMBER,
  resolveMediaSrc
} from "./storage.js";

export const STORY_THEMES = [
  "linear-gradient(135deg,#1877F2,#0A66C2)",
  "linear-gradient(135deg,#0EA5E9,#2563EB)",
  "linear-gradient(135deg,#4F46E5,#1877F2)",
  "linear-gradient(135deg,#0D9488,#0284C7)",
  "linear-gradient(135deg,#1E3A8A,#3B82F6)"
];

export const GENDER_OPTIONS = ["Male", "Female", "Custom"];

export function computeProfileCompletion(user) {
  const u = user || {};
  const hasPhoto = !!(u.avatarRef || u.avatarPreviewUrl || u.avatarFile);
  const hasBanner = !!(u.coverBannerRef || u.bannerRef || u.bannerPreviewUrl || u.bannerFile);
  const items = [
    { key: "fullName", label: "Full Name", done: String(u.fullName || "").trim().length >= 2 },
    { key: "username", label: "@username", done: String(u.username || "").trim().length >= 3 },
    { key: "phone", label: "Phone Verified", done: u.isPhoneVerified !== false && String(u.phoneNumber || "").trim().length >= 10 },
    { key: "email", label: "Email", done: /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(u.email || "").trim()) },
    { key: "dateOfBirth", label: "Date of Birth", done: String(u.dateOfBirth || "").trim().length >= 6 },
    { key: "gender", label: "Gender", done: String(u.gender || "").trim().length >= 2 },
    { key: "city", label: "Current City", done: String(u.city || "").trim().length >= 2 },
    { key: "country", label: "Country", done: String(u.country || "").trim().length >= 2 },
    { key: "bio", label: "Bio", done: String(u.bio || "").trim().length >= 3 },
    { key: "avatar", label: "Profile Photo", done: hasPhoto },
    { key: "banner", label: "Cover Banner", done: hasBanner }
  ];
  const completedCount = items.filter((i) => i.done).length;
  const totalCount = items.length;
  const percent = Math.round((completedCount / totalCount) * 100);
  return {
    items,
    completedCount,
    totalCount,
    percent,
    isComplete: completedCount === totalCount
  };
}

export function esc(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function logoMarkHtml(size = 38, radius = 12) {
  return `<span class="vibness-logo-mark" style="width:${size}px;height:${size}px;border-radius:${radius}px;">
    <img src="./web/assets/vibness-logo.svg" alt="Vibness logo" />
  </span>`;
}

function avatarHtml(fullName, avatarRef, size = 42) {
  const palettes = [
    "linear-gradient(135deg,#1877F2,#0A66C2)",
    "linear-gradient(135deg,#0EA5E9,#1877F2)",
    "linear-gradient(135deg,#2563EB,#1E40AF)",
    "linear-gradient(135deg,#0284C7,#0369A1)"
  ];
  let hash = 0;
  for (let i = 0; i < (fullName || "").length; i++) {
    hash = ((hash << 5) - hash + fullName.charCodeAt(i)) | 0;
  }
  const bg = palettes[Math.abs(hash) % palettes.length];
  const initials = (fullName || "V")
    .trim()
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((w) => w[0].toUpperCase())
    .join("") || "V";
  const src = typeof avatarRef === "string" && (avatarRef.startsWith("blob:") || avatarRef.startsWith("data:"))
    ? avatarRef
    : resolveMediaSrc(avatarRef);
  return `<span class="creator-avatar" style="width:${size}px;height:${size}px;background:${bg};font-size:${Math.round(size * 0.36)}px;">
    ${src ? `<img src="${esc(src)}" alt="${esc(fullName)}" />` : esc(initials)}
  </span>`;
}

export function formatRelativeTime(createdAtMillis, fallback = "Just now") {
  const ts = Number(createdAtMillis || 0);
  if (!Number.isFinite(ts) || ts <= 0) return fallback || "Just now";
  const diffSec = Math.floor((Date.now() - ts) / 1000);
  if (diffSec < 0 || diffSec < 60) return "Just now";
  const diffMin = Math.floor(diffSec / 60);
  if (diffMin < 60) return diffMin === 1 ? "1 min ago" : `${diffMin} mins ago`;
  const diffHr = Math.floor(diffMin / 60);
  if (diffHr < 24) return diffHr === 1 ? "1 hour ago" : `${diffHr} hours ago`;
  const diffDays = Math.floor(diffHr / 24);
  if (diffDays < 30) return diffDays === 1 ? "1 day ago" : `${diffDays} days ago`;
  const diffMonths = Math.floor(diffDays / 30);
  if (diffMonths < 12) return diffMonths === 1 ? "1 month ago" : `${diffMonths} months ago`;
  const diffYears = Math.floor(diffMonths / 12);
  return diffYears === 1 ? "1 year ago" : `${diffYears} years ago`;
}

function verifiedBadgeHtml(size = 16) {
  return `<span class="verified-badge" title="Verified">${icon("verified", size, "#1877F2")}</span>`;
}

function copyUsernameBtnHtml(username) {
  if (!username) return "";
  return `<button type="button" class="copy-handle-btn" data-action="copy-username" data-username="${esc(username)}" title="Copy ${esc(username)}" aria-label="Copy username ${esc(username)}">${icon("copy", 14, "#1877F2")}</button>`;
}

function promotedBadgeHtml(promo) {
  return `<span class="promoted-badge">${icon("bolt", 13, "#1877F2")} <span>${esc(promo.statusLabel || "Promoted")}</span></span>`;
}

export function renderIntroScreen() {
  return `
    <section class="intro-screen" aria-label="Vibness launch intro">
      <div class="intro-backdrop-rings">
        <div class="intro-ring intro-ring-glow"></div>
        <div class="intro-ring intro-ring-1"></div>
        <div class="intro-ring intro-ring-2"></div>
        <svg class="intro-wave-svg" viewBox="0 0 1200 120" preserveAspectRatio="none">
          <defs>
            <linearGradient id="waveGrad" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stop-color="transparent"/>
              <stop offset="25%" stop-color="rgba(24,119,242,0.35)"/>
              <stop offset="50%" stop-color="rgba(10,102,194,0.55)"/>
              <stop offset="75%" stop-color="rgba(24,119,242,0.35)"/>
              <stop offset="100%" stop-color="transparent"/>
            </linearGradient>
          </defs>
          <path class="intro-wave-path" fill="none" stroke="url(#waveGrad)" stroke-width="4" stroke-linecap="round"
            d="M0,60 Q75,20 150,60 T300,60 T450,60 T600,60 T750,60 T900,60 T1050,60 T1200,60" />
        </svg>
      </div>

      <div></div>

      <div class="intro-center">
        <div class="intro-logo-box">
          <img src="./web/assets/vibness-logo.svg" alt="Vibness logo" />
        </div>
        <h1 class="intro-brand-title">Vibness</h1>
        <p class="intro-tagline">Stories • Posts • Reels • Videos • Analytics • Calls</p>
        <p class="intro-subline">Fast, clean social network in White &amp; Blue</p>
      </div>

      <div class="intro-actions">
        <button class="intro-enter-btn" data-action="enter-vibness">
          <span>Enter Vibness</span>
          ${icon("forward", 18, "#FFFFFF")}
        </button>
        <a class="download-app-btn" style="width:100%;" href="${esc(VIBNESS_APK_DOWNLOAD_URL)}" target="_blank" rel="noopener" data-testid="intro-download-apk-btn">
          ${icon("download", 18, "#1877F2")}
          <span>Download App (APK)</span>
        </a>
      </div>
    </section>
  `;
}

export function renderAuthScreen(ui, drafts) {
  const mode = ui.authMode;
  const selectedGender = drafts.regGender || "";
  return `
    <section class="auth-screen">
      <div class="auth-header">
        ${logoMarkHtml(62, 18)}
        <h1 class="auth-title" style="color:var(--crimson-primary);">Vibness</h1>
        <p class="auth-subtitle">Connect, share &amp; vibe</p>
      </div>

      <div class="auth-card">
        ${ui.authError ? `<div class="auth-error-banner">${esc(ui.authError)}</div>` : ""}

        ${mode !== "FORGOT_PASSWORD" ? `
          <div class="auth-tabs" role="tablist">
            <button class="auth-tab ${mode === "LOGIN" ? "active" : ""}" data-action="switch-auth-mode" data-mode="LOGIN">Log In</button>
            <button class="auth-tab ${mode === "REGISTER" ? "active" : ""}" data-action="switch-auth-mode" data-mode="REGISTER">Create Account</button>
          </div>
        ` : ""}

        ${mode === "LOGIN" ? `
          <form class="auth-form" data-form="login">
            <div class="field-group">
              <label class="field-label" for="login-phone">Phone Number</label>
              <div class="input-wrap">
                ${icon("phoneAndroid", 18, "#1877F2")}
                <input id="login-phone" name="phone" type="tel" maxlength="13" placeholder="01XXXXXXXXX" value="${esc(drafts.loginPhone || "")}" required />
              </div>
            </div>
            <div class="field-group">
              <label class="field-label" for="login-password">Password</label>
              <div class="input-wrap">
                ${icon("lock", 18, "#1877F2")}
                <input id="login-password" name="password" type="password" placeholder="Enter your password" required />
              </div>
            </div>
            <button type="button" class="btn-link-amber" data-action="switch-auth-mode" data-mode="FORGOT_PASSWORD">Forgot Password?</button>
            <button type="submit" class="btn-primary-crimson">Log In</button>
          </form>
        ` : mode === "REGISTER" ? (() => {
          const step = Math.min(7, Math.max(1, Number(drafts.regStep || 1)));
          const pct = Math.round((step / 7) * 100);
          const titles = [
            "",
            "What's your name?",
            "Verify your phone number",
            "Create a password",
            "What's your gender?",
            "When's your birthday?",
            "Where do you live?",
            "What's your email address?"
          ];
          const subs = [
            "",
            "Enter your real full name and choose a unique @username.",
            "We'll send a 6-digit OTP code via SMS to confirm your number.",
            "Use at least 6 characters to keep your account secure.",
            "Your gender is kept strictly private inside Settings.",
            "Your date of birth is kept strictly private and never shown publicly.",
            "Share your city, hometown, and country (all kept strictly private).",
            "Add your email to complete signup. All personal info stays private."
          ];
          return `
            <form class="auth-form" data-form="register" data-testid="register-wizard-form">
              <div class="wizard-header">
                <div class="wizard-meta-row">
                  <span>Step ${step} of 7</span>
                  <span>${pct}%</span>
                </div>
                <div class="wizard-progress-track">
                  <div class="wizard-progress-fill" style="width:${pct}%;"></div>
                </div>
                <h2 class="wizard-step-title">${titles[step]}</h2>
                <p class="wizard-step-sub">${subs[step]}</p>
              </div>

              ${step === 1 ? `
                <div class="field-group">
                  <label class="field-label" for="reg-fullname">Full Name</label>
                  <div class="input-wrap">
                    ${icon("profile", 18, "#1877F2")}
                    <input id="reg-fullname" name="fullName" type="text" placeholder="e.g. Rafiq Hasan" value="${esc(drafts.regFullName || "")}" required />
                  </div>
                </div>
                <div class="field-group">
                  <label class="field-label" for="reg-username">@username</label>
                  <div class="input-wrap">
                    ${icon("at", 18, "#1877F2")}
                    <input id="reg-username" name="username" type="text" placeholder="e.g. @rafiq.creates" value="${esc(drafts.regUsername || "")}" required />
                  </div>
                </div>
              ` : step === 2 ? `
                <div class="phone-otp-row">
                  <div class="field-group">
                    <label class="field-label" for="reg-phone">Phone Number</label>
                    <div class="input-wrap">
                      ${icon("phoneAndroid", 18, "#1877F2")}
                      <input id="reg-phone" name="phone" type="tel" maxlength="13" placeholder="01XXXXXXXXX" value="${esc(drafts.regPhone || "")}" required />
                    </div>
                  </div>
                  <button type="button" class="btn-outline-amber" data-action="send-register-otp">Send OTP</button>
                </div>
                <div class="phone-otp-row">
                  <div class="field-group">
                    <label class="field-label" for="reg-otp">6-Digit OTP Code</label>
                    <div class="input-wrap">
                      <input id="reg-otp" name="otp" type="text" inputmode="numeric" maxlength="6" placeholder="Enter 6-digit SMS code" value="${esc(drafts.regOtp || "")}" required />
                    </div>
                  </div>
                  <button type="button" class="btn-outline-crimson" data-action="confirm-reg-otp">Confirm OTP</button>
                </div>
                ${drafts.regOtpVerified ? `
                  <div class="otp-verified-pill">
                    ${icon("check", 16, "#42B72A")}
                    <span>Phone verified (${esc(drafts.regVerifiedPhone || drafts.regPhone)})</span>
                  </div>
                ` : ""}
              ` : step === 3 ? `
                <div class="field-group">
                  <label class="field-label" for="reg-password">Password</label>
                  <div class="input-wrap">
                    ${icon("lock", 18, "#1877F2")}
                    <input id="reg-password" name="password" type="password" placeholder="At least 6 characters" value="${esc(drafts.regPassword || "")}" required />
                  </div>
                </div>
                <div class="field-group">
                  <label class="field-label" for="reg-confirm">Confirm Password</label>
                  <div class="input-wrap">
                    ${icon("lock", 18, "#1877F2")}
                    <input id="reg-confirm" name="confirmPassword" type="password" placeholder="Re-enter password" value="${esc(drafts.regConfirmPassword || "")}" required />
                  </div>
                </div>
              ` : step === 4 ? `
                <div class="field-group">
                  <span class="field-label">Gender</span>
                  <input id="reg-gender-input" name="gender" type="hidden" value="${esc(selectedGender)}" />
                  <div class="gender-chips" role="radiogroup" aria-label="Gender">
                    ${GENDER_OPTIONS.map((g) => `
                      <button type="button" class="gender-chip ${selectedGender === g ? "active" : ""}" data-action="select-reg-gender" data-gender="${g}">${g}</button>
                    `).join("")}
                  </div>
                </div>
              ` : step === 5 ? `
                <div class="field-group">
                  <label class="field-label" for="reg-dob">Date of Birth</label>
                  <div class="input-wrap">
                    ${icon("calendar", 18, "#1877F2")}
                    <input id="reg-dob" name="dateOfBirth" type="date" value="${esc(drafts.regDob || "")}" required />
                  </div>
                </div>
              ` : step === 6 ? `
                <div class="field-group">
                  <label class="field-label" for="reg-city">Current City</label>
                  <div class="input-wrap">
                    ${icon("city", 18, "#1877F2")}
                    <input id="reg-city" name="city" type="text" placeholder="e.g. Dhaka" value="${esc(drafts.regCity || "")}" required />
                  </div>
                </div>
                <div class="field-group">
                  <label class="field-label" for="reg-hometown">Hometown (Optional)</label>
                  <div class="input-wrap">
                    ${icon("locationPin", 18, "#1877F2")}
                    <input id="reg-hometown" name="hometown" type="text" placeholder="e.g. Chattogram" value="${esc(drafts.regHometown || "")}" />
                  </div>
                </div>
                <div class="field-group">
                  <label class="field-label" for="reg-country">Country</label>
                  <div class="input-wrap">
                    ${icon("globe", 18, "#1877F2")}
                    <input id="reg-country" name="country" type="text" placeholder="e.g. Bangladesh" value="${esc(drafts.regCountry || "")}" required />
                  </div>
                </div>
              ` : `
                <div class="field-group">
                  <label class="field-label" for="reg-email">Email Address</label>
                  <div class="input-wrap">
                    ${icon("mail", 18, "#1877F2")}
                    <input id="reg-email" name="email" type="email" placeholder="you@example.com" value="${esc(drafts.regEmail || "")}" required />
                  </div>
                </div>
                <div class="privacy-banner">
                  ${icon("shield", 18, "#42B72A")}
                  <span>All personal details (phone, email, birthday, gender, city, hometown &amp; country) are kept <strong>strictly private &amp; secure</strong>. Only you can see them in Settings.</span>
                </div>
                <div class="auto-verify-note">
                  ${icon("verified", 18, "#1877F2")}
                  <span>After signup, add your Bio, Profile Photo &amp; Cover Banner to reach 100% and automatically unlock your <strong>Blue Verified Badge</strong>!</span>
                </div>
              `}

              <div class="wizard-actions-row">
                ${step > 1 ? `<button type="button" class="btn-outline-crimson" data-action="reg-back">${icon("back", 16, "#1877F2")} Back</button>` : ""}
                ${step < 7
                  ? `<button type="button" class="btn-primary-crimson" data-action="reg-next">Next ${icon("forward", 16, "#FFFFFF")}</button>`
                  : `<button type="submit" class="btn-primary-crimson">Create Account</button>`
                }
              </div>
            </form>
          `;
        })() : `
          <form class="auth-form" data-form="forgot">
            <h2 style="margin:0;font-family:var(--font-display);font-size:1.25rem;">Reset Password</h2>
            <p style="margin:0;font-size:0.86rem;color:var(--text-secondary);">Enter your phone number to receive a 6-digit recovery OTP.</p>
            <div class="phone-otp-row">
              <div class="field-group">
                <label class="field-label" for="forgot-phone">Phone Number</label>
                <div class="input-wrap">
                  ${icon("phoneAndroid", 18, "#1877F2")}
                  <input id="forgot-phone" name="phone" type="tel" maxlength="13" placeholder="01XXXXXXXXX" value="${esc(drafts.forgotPhone || "")}" required />
                </div>
              </div>
              <button type="button" class="btn-outline-amber" data-action="send-reset-otp">Send OTP</button>
            </div>
            <div class="field-group">
              <label class="field-label" for="forgot-otp">OTP Code</label>
              <div class="input-wrap">
                <input id="forgot-otp" name="otp" type="text" inputmode="numeric" maxlength="6" placeholder="6-digit SMS code" value="${esc(drafts.forgotOtp || "")}" required />
              </div>
            </div>
            <div class="field-group">
              <label class="field-label" for="forgot-new-pw">New Password</label>
              <div class="input-wrap">
                ${icon("lock", 18, "#1877F2")}
                <input id="forgot-new-pw" name="newPassword" type="password" placeholder="New password" required />
              </div>
            </div>
            <div class="field-group">
              <label class="field-label" for="forgot-confirm-pw">Confirm New Password</label>
              <div class="input-wrap">
                ${icon("lock", 18, "#1877F2")}
                <input id="forgot-confirm-pw" name="confirmNewPassword" type="password" placeholder="Confirm new password" required />
              </div>
            </div>
            <button type="submit" class="btn-deep-crimson">Update Password</button>
            <button type="button" class="btn-link-amber btn-link-center" data-action="switch-auth-mode" data-mode="LOGIN">Back to Log In</button>
          </form>
        `}
      </div>
    </section>
  `;
}

export function renderSmsToast(sms) {
  if (!sms) return "";
  return `
    <div class="sms-toast" role="status">
      <div class="sms-toast-icon">${icon("sms", 20, "#1877F2")}</div>
      <div class="sms-toast-body">
        <div class="sms-toast-title">SMS OTP • ${esc(sms.purpose)}</div>
        <div class="sms-toast-msg">To ${esc(sms.phoneNumber)}: Your Vibness OTP is <strong>${esc(sms.otpCode)}</strong></div>
      </div>
      <button class="icon-circle-btn" style="width:36px;height:36px;border:none;background:transparent;" data-action="dismiss-sms" aria-label="Dismiss SMS">
        ${icon("close", 18, "#65676B")}
      </button>
    </div>
  `;
}

function emptyStateHtml(title, subtitle, buttonLabel, action) {
  return `
    <div class="empty-state-wrap">
      <div class="empty-state-card">
        <div class="empty-icon-circle">${icon("sparkles", 28, "#1877F2")}</div>
        <h2>${esc(title)}</h2>
        <p>${esc(subtitle)}</p>
        <button class="create-pill-btn" style="min-height:44px;padding:0 18px;" data-action="${esc(action)}">
          ${icon("plus", 18, "#FFFFFF")}
          <span>${esc(buttonLabel)}</span>
        </button>
      </div>
    </div>
  `;
}

export function renderStoriesStrip(stories, activeUser) {
  const activeStories = (stories || []).filter((s) => !s.expiresAtMillis || s.expiresAtMillis > Date.now());
  return `
    <div class="stories-strip" aria-label="Stories">
      <button class="story-card add-story" data-action="open-create-story" data-testid="add-story-btn">
        <span class="story-card-add-circle">${icon("plus", 22, "#FFFFFF")}</span>
        <span style="font-size:0.74rem;font-weight:700;line-height:1.2;">Add Story</span>
      </button>
      ${activeStories.map((s, idx) => {
        const mediaSrc = resolveMediaSrc(s.mediaRef);
        const themeBg = STORY_THEMES[s.themeIndex % STORY_THEMES.length] || STORY_THEMES[0];
        return `
          <button class="story-card" style="background:${themeBg};" data-action="open-story-viewer" data-index="${idx}" data-testid="story-card-${esc(s.id)}">
            ${mediaSrc ? `<img class="story-card-bg" src="${esc(mediaSrc)}" alt="${esc(s.creatorName)}'s story" />` : ""}
            <div class="story-card-scrim"></div>
            <div class="story-card-avatar">
              ${avatarHtml(s.creatorName, s.creatorAvatarRef, 30)}
            </div>
            ${!mediaSrc && s.text ? `<div style="position:relative;z-index:2;font-size:0.68rem;font-weight:700;color:#FFFFFF;line-height:1.25;overflow:hidden;display:-webkit-box;-webkit-line-clamp:3;-webkit-box-orient:vertical;">${esc(s.text)}</div>` : ""}
            <div class="story-card-name">
              ${esc(s.creatorName)}${s.creatorVerified ? " ✓" : ""}
            </div>
          </button>
        `;
      }).join("")}
    </div>
  `;
}

export function renderFeedCard(post, currentUser, reasonLabel = null, openMenuPostId = null) {
  const currentUserId = typeof currentUser === "string" ? currentUser : currentUser?.id;
  const followingIds = Array.isArray(currentUser?.followingUserIds) ? currentUser.followingUserIds : [];
  const isLiked = (post.likedByUserIds || []).includes(currentUserId);
  const isOwner = !!currentUserId && post.creator?.id === currentUserId;
  const isFollowing = !!post.creator?.id && followingIds.includes(post.creator.id);
  const typeObj = CONTENT_TYPES.find((t) => t.id === post.type) || CONTENT_TYPES[1];
  const mediaSrc = resolveMediaSrc(post.mediaRef);
  const isVideoType = post.type === "REEL" || post.type === "LONG_VIDEO";
  const views = Math.max(1, post.viewsCount || 1);
  const likes = (post.likedByUserIds || []).length;
  const comments = (post.comments || []).length;
  const shares = post.sharesCount || 0;
  const audience = post.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC";
  const audienceLabel = audience === "FRIENDS" ? "Friends" : "Public";
  const relTime = formatRelativeTime(post.createdAtMillis, post.createdAt);
  const isMenuOpen = openMenuPostId === post.id;

  return `
    <article class="feed-card fb-feed-card ${post.promotionInfo ? "promoted" : ""}" data-post-id="${esc(post.id)}">
      ${reasonLabel ? `
        <div class="rank-bar">
          <span class="rank-pill">${icon("trending", 12, "#0A66C2")} <span>${esc(reasonLabel)}</span></span>
          <span class="views-pill">${icon("eye", 13, "#65676B")} ${formatCompactCount(views)} views</span>
        </div>
      ` : ""}

      <div class="fb-post-header">
        ${avatarHtml(post.creator?.fullName || "Creator", post.creator?.avatarRef, 44)}
        <div class="post-author-meta">
          <div class="post-author-name">
            <span>${esc(post.creator?.fullName || "Creator")}</span>
            ${post.creator?.isVerified === true ? verifiedBadgeHtml(15) : ""}
          </div>
          <div class="fb-author-meta-line">
            <span>${esc(relTime)}</span>
            <span aria-hidden="true">•</span>
            <span class="fb-audience-inline" title="${audienceLabel}">
              ${icon(audience === "FRIENDS" ? "group" : "globe", 12, "#65676B")}
              <span>${audienceLabel}</span>
            </span>
          </div>
        </div>

        ${!isOwner && post.creator?.id ? `
          <button type="button" class="follow-pill-btn ${isFollowing ? "following" : ""}" data-action="toggle-follow" data-user-id="${esc(post.creator.id)}" data-testid="follow-btn-${esc(post.id)}">
            ${icon(isFollowing ? "personCheck" : "personAdd", 15, isFollowing ? "#050505" : "#1877F2")}
            <span>${isFollowing ? "Following" : "Follow"}</span>
          </button>
        ` : ""}

        <div class="post-menu-wrap">
          <button type="button" class="post-menu-trigger" data-action="toggle-post-menu" data-post-id="${esc(post.id)}" aria-label="Post options" aria-expanded="${isMenuOpen}" data-testid="post-menu-btn-${esc(post.id)}">
            ${icon("moreHoriz", 22, "#65676B")}
          </button>
          ${isMenuOpen ? `
            <div class="post-dropdown-menu" role="menu" data-testid="post-menu-${esc(post.id)}">
              ${isOwner ? `
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="open-edit-post" data-post-id="${esc(post.id)}">
                  ${icon("edit", 18, "#050505")}
                  <span>Edit Post</span>
                </button>
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="open-analytics">
                  ${icon("barChart", 18, "#1877F2")}
                  <span>View Post Insights</span>
                </button>
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="open-promote" data-post-id="${esc(post.id)}">
                  ${icon("bolt", 18, post.promotionInfo ? "#2D8A1A" : "#1877F2")}
                  <span>${post.promotionInfo ? "Promoted • View" : "Promote / Boost Post"}</span>
                </button>
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="copy-post-link" data-post-id="${esc(post.id)}">
                  ${icon("link", 18, "#050505")}
                  <span>Copy Post Link</span>
                </button>
                <hr class="post-divider" style="margin:3px 6px;" />
                <button type="button" class="post-dropdown-item danger" role="menuitem" data-action="delete-post" data-post-id="${esc(post.id)}">
                  ${icon("trash", 18, "#E41E3F")}
                  <span>Delete Post</span>
                </button>
              ` : `
                ${post.creator?.id ? `
                  <button type="button" class="post-dropdown-item" role="menuitem" data-action="toggle-follow" data-user-id="${esc(post.creator.id)}">
                    ${icon(isFollowing ? "personCheck" : "personAdd", 18, "#1877F2")}
                    <span>${isFollowing ? "Unfollow" : "Follow"} ${esc((post.creator.fullName || "Creator").split(" ")[0])}</span>
                  </button>
                ` : ""}
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="start-chat-direct" data-query="${esc(post.creator?.username || "")}">
                  ${icon("messages", 18, "#050505")}
                  <span>Message Creator</span>
                </button>
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="open-promote" data-post-id="${esc(post.id)}">
                  ${icon("bolt", 18, "#1877F2")}
                  <span>Promote / Boost Post</span>
                </button>
                <button type="button" class="post-dropdown-item" role="menuitem" data-action="copy-post-link" data-post-id="${esc(post.id)}">
                  ${icon("link", 18, "#050505")}
                  <span>Copy Post Link</span>
                </button>
              `}
            </div>
          ` : ""}
        </div>
      </div>

      ${post.promotionInfo ? promotedBadgeHtml(post.promotionInfo) : ""}

      ${post.title ? `<h3 class="post-title">${esc(post.title)}</h3>` : ""}

      ${post.type === "TEXT" && !mediaSrc
        ? `<div class="fb-post-body-text">${esc(post.caption)}</div>`
        : `
          ${post.caption ? `<p class="post-caption">${esc(post.caption)}</p>` : ""}
          ${(mediaSrc || isVideoType) ? `
            <div class="post-media-box ${post.type === "REEL" ? "reel-height" : ""}" data-action="${post.type === "REEL" ? "open-reel-from-feed" : post.type === "LONG_VIDEO" ? "open-video-player" : ""}" data-post-id="${esc(post.id)}">
              ${mediaSrc
                ? (isVideoType ? `<video src="${esc(mediaSrc)}" muted playsinline preload="metadata"></video>` : `<img src="${esc(mediaSrc)}" alt="${esc(post.title || post.caption)}" />`)
                : `<div style="text-align:center;padding:16px;"><div style="height:44px"></div><span style="font-size:0.84rem;font-weight:600;color:var(--amber-secondary);">${esc(post.title || typeObj.label)}</span></div>`
              }
              ${isVideoType ? `<div class="media-play-circle">${icon("play", 28, "#FFFFFF")}</div>` : ""}
              ${post.durationText ? `<span class="duration-badge">${esc(post.durationText)}</span>` : ""}
            </div>
          ` : ""}
        `
      }

      ${((post.hashtags || []).length || (post.keywords || []).length) ? `
        <div class="tags-row">
          ${(post.hashtags || []).map((tag) => `<button type="button" class="tag-chip hash" data-action="tap-tag" data-tag="${esc(tag)}">${esc(tag)}</button>`).join("")}
          ${(post.keywords || []).map((kw) => `<button type="button" class="tag-chip kw" data-action="tap-tag" data-tag="${esc(kw)}">${esc(kw)}</button>`).join("")}
        </div>
      ` : ""}

      <div class="fb-post-stats-row">
        <div class="fb-stats-left">
          <span class="like-circle-badge">${icon("thumbUp", 11, "#FFFFFF")}</span>
          <span>${formatCompactCount(likes)}</span>
        </div>
        <div class="fb-stats-right">
          <button type="button" class="post-stats-link-btn" data-action="open-comments" data-post-id="${esc(post.id)}">${formatCompactCount(comments)} ${comments === 1 ? "comment" : "comments"}</button>
          <span>• ${formatCompactCount(shares)} ${shares === 1 ? "share" : "shares"}</span>
          <span>• ${formatCompactCount(views)} views</span>
        </div>
      </div>

      <hr class="post-divider" />

      <div class="fb-actions-bar" role="group" aria-label="Post actions">
        <button type="button" class="fb-action-btn ${isLiked ? "active" : ""}" data-action="toggle-like" data-post-id="${esc(post.id)}" data-testid="like-btn-${esc(post.id)}">
          ${icon(isLiked ? "thumbUp" : "thumbUpOutline", 19, isLiked ? "#1877F2" : "#65676B")}
          <span>Like</span>
        </button>
        <button type="button" class="fb-action-btn" data-action="open-comments" data-post-id="${esc(post.id)}" data-testid="comment-btn-${esc(post.id)}">
          ${icon("comment", 18, "#65676B")}
          <span>Comment</span>
        </button>
        <button type="button" class="fb-action-btn" data-action="open-share-sheet" data-post-id="${esc(post.id)}" data-testid="share-btn-${esc(post.id)}">
          ${icon("share", 18, "#65676B")}
          <span>Share</span>
        </button>
      </div>
    </article>
  `;
}

export function renderMainShell(store, ui, activeUser) {
  const tabs = [
    { id: "HOME", label: "Home", icon: "home" },
    { id: "REELS", label: "Reels", icon: "reels" },
    { id: "ANALYTICS", label: "Analytics", icon: "barChart" },
    { id: "MESSAGES", label: "Messages", icon: "messages" },
    { id: "PROFILE", label: "Profile", icon: "profile" }
  ];

  let screenHtml = "";
  if (ui.selectedTab === "HOME") screenHtml = renderHomeScreen(store, ui, activeUser);
  else if (ui.selectedTab === "REELS") screenHtml = renderReelsScreen(store, ui, activeUser);
  else if (ui.selectedTab === "ANALYTICS") screenHtml = renderAnalyticsDashboardScreen(store, ui, activeUser);
  else if (ui.selectedTab === "MESSAGES") screenHtml = renderMessagesScreen(store, ui, activeUser);
  else screenHtml = renderProfileScreen(store, ui, activeUser);

  const navItemsHtml = tabs
    .map(
      (t) => `
      <button class="nav-item ${ui.selectedTab === t.id ? "active" : ""}" data-action="select-tab" data-tab="${t.id}" aria-label="${t.label}">
        <span class="nav-pill">${icon(t.icon, 21, ui.selectedTab === t.id ? "#1877F2" : "#65676B")}</span>
        <span>${t.label}</span>
      </button>
    `
    )
    .join("");

  return `
    <div class="app-shell">
      <aside class="nav-rail" aria-label="Primary Navigation">
        <div style="margin-bottom:10px;">${logoMarkHtml(42, 13)}</div>
        ${navItemsHtml}
      </aside>
      <main class="main-content">${screenHtml}</main>
      <nav class="bottom-nav" aria-label="Bottom Navigation">${navItemsHtml}</nav>
    </div>
  `;
}

function renderHomeScreen(store, ui, activeUser) {
  const signals = store.signalsByUser[activeUser.id];
  const notifs = store.notificationsByUser[activeUser.id] || [];
  const unreadCount = notifs.filter((n) => !n.isRead).length;
  const basePosts = ui.selectedFeedFilter
    ? store.posts.filter((p) => p.type === ui.selectedFeedFilter)
    : store.posts;
  const ranked = rankPosts(basePosts, signals, ui.feedSortMode, ui.searchQuery);

  const q = ui.searchQuery.trim().toLowerCase();
  const matchingUsers = q
    ? Object.values(store.users).filter(
        (u) => u.fullName.toLowerCase().includes(q) || u.username.toLowerCase().includes(q)
      )
    : [];

  return `
    <div class="screen-container">
      <header class="home-top-bar">
        <div class="brand-lockup">
          ${logoMarkHtml(38, 12)}
          <div>
            <h1>Vibness</h1>
            <div class="handle">${esc(activeUser.username)}</div>
          </div>
        </div>
        <div class="top-actions">
          <a class="icon-circle-btn" href="${esc(VIBNESS_APK_DOWNLOAD_URL)}" target="_blank" rel="noopener" aria-label="Download App APK" title="Download App (APK)" data-testid="home-download-apk-btn">
            ${icon("download", 20, "#1877F2")}
          </a>
          <button class="icon-circle-btn" data-action="open-analytics" aria-label="Creator Analytics Dashboard" title="Analytics Dashboard" data-testid="home-analytics-btn">
            ${icon("barChart", 20, "#1877F2")}
          </button>
          <button class="icon-circle-btn" data-action="open-notifications" aria-label="Notifications">
            ${icon("bell", 20, unreadCount > 0 ? "#1877F2" : "#050505")}
            ${unreadCount > 0 ? `<span class="notif-badge">${unreadCount > 9 ? "9+" : unreadCount}</span>` : ""}
          </button>
          <button class="create-pill-btn" data-action="open-create-post" data-type="TEXT">
            ${icon("plus", 18, "#FFFFFF")}
            <span>Create</span>
          </button>
        </div>
      </header>

      <div class="search-bar-wrap">
        ${icon("search", 20, "#1877F2")}
        <input id="home-search-input" type="search" placeholder="Search posts, videos, keywords, #hashtags, users..." value="${esc(ui.searchQuery)}" />
        ${ui.searchQuery ? `<button data-action="clear-search" aria-label="Clear search">${icon("close", 18, "#65676B")}</button>` : ""}
      </div>

      ${renderStoriesStrip(store.stories, activeUser)}

      ${matchingUsers.length ? `
        <div class="matching-users-card">
          <div style="font-size:0.82rem;font-weight:700;color:var(--amber-secondary);">Creators Matching "${esc(ui.searchQuery)}"</div>
          ${matchingUsers.slice(0, 4).map((m) => `
            <div class="matching-user-row">
              <div style="display:flex;align-items:center;gap:10px;">
                ${avatarHtml(m.fullName, m.avatarRef, 36)}
                <div>
                  <div style="display:flex;align-items:center;gap:4px;font-weight:700;font-size:0.9rem;">
                    <span>${esc(m.fullName)}</span>
                    ${m.isVerified ? verifiedBadgeHtml(14) : ""}
                  </div>
                  <div style="display:flex;align-items:center;gap:6px;font-size:0.74rem;color:var(--text-muted);">
                    <span>${esc(m.username)}</span>
                    ${copyUsernameBtnHtml(m.username)}
                  </div>
                </div>
              </div>
              <button class="btn-outline-crimson" style="min-height:36px;padding:0 12px;" data-action="start-chat-direct" data-query="${esc(m.username)}">Message</button>
            </div>
          `).join("")}
        </div>
      ` : ""}

      <button class="quick-composer-card" data-action="open-create-post" data-type="TEXT">
        ${avatarHtml(activeUser.fullName, activeUser.avatarRef, 40)}
        <div>
          <div style="font-size:0.88rem;color:var(--text-secondary);">What's on your mind, ${esc((activeUser.fullName || "Creator").split(" ")[0])}?</div>
          <div style="font-size:0.74rem;color:var(--crimson-primary);font-weight:600;margin-top:2px;">Post • Reel • Video • Live views &amp; insights</div>
        </div>
      </button>

      <div class="chip-scroll-row">
        ${FEED_SORT_MODES.map((m) => `
          <button class="filter-chip ${ui.feedSortMode === m.id ? "active-crimson" : ""}" data-action="select-sort" data-sort="${m.id}">
            ${m.id === "TRENDING" ? icon("trending", 15, "currentColor") : ""}
            <span>${m.label}</span>
          </button>
        `).join("")}
      </div>

      <div class="chip-scroll-row">
        <button class="filter-chip ${ui.selectedFeedFilter === null ? "active-amber" : ""}" data-action="select-filter" data-filter="">All</button>
        ${CONTENT_TYPES.map((t) => `
          <button class="filter-chip ${ui.selectedFeedFilter === t.id ? "active-amber" : ""}" data-action="select-filter" data-filter="${t.id}">${t.label}</button>
        `).join("")}
      </div>

      ${ranked.length === 0
        ? emptyStateHtml(
            ui.searchQuery ? `No results for "${ui.searchQuery}"` : "No posts yet. Be the first to share your vibe!",
            ui.searchQuery ? "Try another keyword, #hashtag, or creator handle." : "Upload a text post, photo, short reel, or long video with keywords & #hashtags.",
            ui.searchQuery ? "Clear Search" : "Create First Post",
            ui.searchQuery ? "clear-search" : "open-create-post"
          )
        : `<div class="feed-list">${ranked.map((r) => renderFeedCard(r.post, activeUser, r.reasonLabel, ui.openMenuPostId)).join("")}</div>`
      }
    </div>
  `;
}

function renderReelsScreen(store, ui, activeUser) {
  const signals = store.signalsByUser[activeUser.id];
  const reels = rankPosts(store.posts.filter((p) => p.type === "REEL"), signals, "FOR_YOU", ui.searchQuery).map((r) => r.post);

  if (!reels.length) {
    return `
      <div class="screen-container">
        ${emptyStateHtml(
          "No reels yet",
          "Upload a short vertical video with #hashtags to start the Vibness Reels feed.",
          "Create Reel",
          "open-create-reel"
        )}
      </div>
    `;
  }

  return `
    <div class="reels-viewport">
      ${reels.map((reel) => {
        const isLiked = (reel.likedByUserIds || []).includes(activeUser.id);
        const isOwner = reel.creator.id === activeUser.id;
        const isPaused = !!ui.pausedReels[reel.id];
        const videoSrc = resolveMediaSrc(reel.mediaRef);
        const views = Math.max(1, reel.viewsCount || 1);
        return `
          <section class="reel-slide" data-reel-id="${esc(reel.id)}">
            ${videoSrc ? `<video class="reel-video-bg" data-reel-video="${esc(reel.id)}" src="${esc(videoSrc)}" loop playsinline ${isPaused ? "" : "autoplay"} ${ui.reelsMuted ? "muted" : ""}></video>` : ""}
            <div class="reel-scrim"></div>

            <div class="reel-top-row">
              <div class="reel-pill">
                <span>Reels</span>
                <span style="color:#93C5FD;">• ${formatCompactCount(views)} views</span>
                ${reel.durationText ? `<span style="color:#FFFFFF;">• ${esc(reel.durationText)}</span>` : ""}
              </div>
              <div class="reel-top-controls">
                <button type="button" class="reel-pill" data-action="toggle-reel-mute" data-post-id="${esc(reel.id)}" aria-label="${ui.reelsMuted ? "Unmute reel sound" : "Mute reel sound"}" data-testid="reel-mute-btn">
                  ${icon(ui.reelsMuted ? "volumeOff" : "volumeUp", 16, ui.reelsMuted ? "#FCA5A5" : "#93C5FD")}
                  <span>${ui.reelsMuted ? "Muted" : "Sound"}</span>
                </button>
                <button type="button" class="reel-pill" data-action="toggle-reel-play" data-post-id="${esc(reel.id)}">
                  ${icon(isPaused ? "play" : "pause", 16, "#FFFFFF")}
                  <span>${isPaused ? "Paused" : "Playing"}</span>
                </button>
              </div>
            </div>

            ${isPaused ? `
              <button class="reel-center-play" data-action="toggle-reel-play" data-post-id="${esc(reel.id)}" aria-label="Resume reel">
                ${icon("play", 38, "#FFFFFF")}
              </button>
            ` : `<div></div>`}

            <div class="reel-bottom-row">
              <div class="reel-info-col">
                ${reel.promotionInfo ? `<span class="promoted-badge" style="background:rgba(24,119,242,0.85);color:#fff;border-color:rgba(255,255,255,0.4);">${icon("bolt", 13, "#FFFFFF")} <span>${esc(reel.promotionInfo.statusLabel || "Promoted")}</span></span>` : ""}
                <div style="display:flex;align-items:center;gap:10px;">
                  ${avatarHtml(reel.creator.fullName, reel.creator.avatarRef, 40)}
                  <div>
                    <div style="display:flex;align-items:center;gap:5px;font-weight:700;font-size:0.92rem;color:#FFFFFF;">
                      <span>${esc(reel.creator.fullName)}</span>
                      ${reel.creator.isVerified ? icon("verified", 15, "#60A5FA") : ""}
                    </div>
                    <div style="font-size:0.75rem;color:#93C5FD;">${esc(reel.creator.username)}</div>
                  </div>
                </div>
                ${reel.title ? `<div style="font-weight:700;font-size:1rem;color:#FFFFFF;">${esc(reel.title)}</div>` : ""}
                ${reel.caption ? `<div style="font-size:0.88rem;color:rgba(255,255,255,0.92);">${esc(reel.caption)}</div>` : ""}
                ${(reel.hashtags || []).length ? `
                  <div style="display:flex;gap:8px;flex-wrap:wrap;">
                    ${reel.hashtags.slice(0, 3).map((tag) => `<button style="color:#93C5FD;font-size:0.76rem;font-weight:700;" data-action="tap-tag" data-tag="${esc(tag)}">${esc(tag)}</button>`).join("")}
                  </div>
                ` : ""}
                <div class="reel-audio-pill">
                  ${icon("music", 14, "#93C5FD")}
                  <span>${esc(reel.creator.fullName)} • Original Audio</span>
                  ${!isPaused ? `<span class="eq-bars"><span></span><span></span></span>` : ""}
                </div>
              </div>

              <div class="reel-actions-col">
                <button class="reel-action-btn" data-action="toggle-like" data-post-id="${esc(reel.id)}">
                  <span class="reel-action-circle">${icon(isLiked ? "heartFilled" : "heart", 21, isLiked ? "#FA383E" : "#FFFFFF")}</span>
                  <span>${formatCompactCount((reel.likedByUserIds || []).length)}</span>
                </button>
                <button class="reel-action-btn" data-action="open-comments" data-post-id="${esc(reel.id)}">
                  <span class="reel-action-circle">${icon("comment", 20, "#FFFFFF")}</span>
                  <span>${(reel.comments || []).length}</span>
                </button>
                <button class="reel-action-btn" data-action="share-post" data-post-id="${esc(reel.id)}">
                  <span class="reel-action-circle">${icon("share", 20, "#FFFFFF")}</span>
                  <span>${formatCompactCount(reel.sharesCount || 0)}</span>
                </button>
                <button class="reel-action-btn" data-action="open-promote" data-post-id="${esc(reel.id)}">
                  <span class="reel-action-circle" style="background:${reel.promotionInfo ? "rgba(66,183,42,0.35)" : "rgba(24,119,242,0.6)"};">
                    ${icon("bolt", 20, "#FFFFFF")}
                  </span>
                  <span>${reel.promotionInfo ? "Promoted" : "Boost"}</span>
                </button>
                ${isOwner ? `
                  <button class="reel-action-btn" data-action="delete-post" data-post-id="${esc(reel.id)}">
                    <span class="reel-action-circle">${icon("trash", 20, "#FF6B81")}</span>
                    <span>Delete</span>
                  </button>
                ` : ""}
              </div>
            </div>

            <div class="reel-progress-bar">
              <div class="reel-progress-fill" style="width:${isPaused ? 28 : 68}%;"></div>
            </div>
          </section>
        `;
      }).join("")}
    </div>
  `;
}

export function renderLongVideoCard(video, currentUserId) {
  const isLiked = (video.likedByUserIds || []).includes(currentUserId);
  const isOwner = video.creator.id === currentUserId;
  const videoSrc = resolveMediaSrc(video.mediaRef);
  const views = Math.max(1, video.viewsCount || 1);

  return `
    <article class="long-video-card ${video.promotionInfo ? "promoted" : ""}">
      <div class="video-thumb-16x9" data-action="open-video-player" data-post-id="${esc(video.id)}">
        ${videoSrc ? `<video src="${esc(videoSrc)}" muted playsinline preload="metadata"></video>` : ""}
        <div class="media-play-circle">${icon("play", 30, "#FFFFFF")}</div>
        <span class="duration-badge">${esc(video.durationText || "08:45")}</span>
        ${video.promotionInfo ? `<div style="position:absolute;top:12px;left:12px;">${promotedBadgeHtml(video.promotionInfo)}</div>` : ""}
      </div>
      <div style="padding:16px;display:flex;flex-direction:column;gap:10px;">
        <h3 class="post-title" style="cursor:pointer;" data-action="open-video-player" data-post-id="${esc(video.id)}">${esc(video.title || video.caption)}</h3>
        ${(video.hashtags || []).length ? `
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            ${video.hashtags.slice(0, 4).map((tag) => `<span style="color:var(--crimson-primary);font-size:0.75rem;font-weight:600;">${esc(tag)}</span>`).join("")}
          </div>
        ` : ""}
        <div class="post-header">
          ${avatarHtml(video.creator.fullName, video.creator.avatarRef, 38)}
          <div class="post-author-meta">
            <div class="post-author-name">
              <span>${esc(video.creator.fullName)}</span>
              ${video.creator.isVerified ? verifiedBadgeHtml(14) : ""}
            </div>
            <div class="post-sub-meta">${esc(video.creator.username)} • ${formatCompactCount(views)} views • ${(video.comments || []).length} comments</div>
          </div>
          <button class="engage-btn ${isLiked ? "liked" : ""}" data-action="toggle-like" data-post-id="${esc(video.id)}">
            ${icon(isLiked ? "heartFilled" : "heart", 18, isLiked ? "#FA383E" : "#4B4F56")}
            <span>${formatCompactCount((video.likedByUserIds || []).length)}</span>
          </button>
          ${isOwner ? `
            <button class="icon-circle-btn" style="width:34px;height:34px;border:none;background:transparent;" data-action="delete-post" data-post-id="${esc(video.id)}" aria-label="Delete video">
              ${icon("trash", 18, "#E41E3F")}
            </button>
          ` : ""}
          <button class="promote-btn ${video.promotionInfo ? "promoted" : ""}" data-action="open-promote" data-post-id="${esc(video.id)}">
            ${icon("bolt", 14, video.promotionInfo ? "#2D8A1A" : "#1877F2")}
            <span>${video.promotionInfo ? "Promoted" : "Boost"}</span>
          </button>
        </div>
      </div>
    </article>
  `;
}

function renderLongVideosScreen(store, ui, activeUser) {
  const signals = store.signalsByUser[activeUser.id];
  const videos = rankPosts(store.posts.filter((p) => p.type === "LONG_VIDEO"), signals, "FOR_YOU", ui.searchQuery).map((r) => r.post);

  return `
    <div class="screen-container">
      <header class="section-header" style="display:flex;justify-content:space-between;align-items:center;gap:12px;">
        <div>
          <h1>Long Videos</h1>
          <p>Ranked by your watch history, keywords &amp; engagement</p>
        </div>
        <button class="create-pill-btn" data-action="open-create-video">
          ${icon("plus", 18, "#FFFFFF")}
          <span>Upload</span>
        </button>
      </header>

      ${!videos.length
        ? emptyStateHtml(
            "No long videos yet",
            "Upload a video with keywords & #hashtags to populate personalized recommendations.",
            "Upload Long Video",
            "open-create-video"
          )
        : `<div class="feed-list">${videos.map((v) => renderLongVideoCard(v, activeUser.id)).join("")}</div>`
      }
    </div>
  `;
}

function renderMessagesScreen(store, ui, activeUser) {
  const userChats = store.chats.filter((c) => (c.participantIds || []).includes(activeUser.id));
  const activeThread = ui.activeChatId ? userChats.find((c) => c.id === ui.activeChatId) : null;

  if (activeThread) {
    const messages = store.chatMessages[activeThread.id] || [];
    return `
      <div class="conversation-shell">
        <div class="conversation-header">
          <button class="icon-circle-btn" style="width:40px;height:40px;border:none;background:transparent;" data-action="close-chat" aria-label="Back to messages">
            ${icon("back", 20, "#050505")}
          </button>
          ${avatarHtml(activeThread.participantName, activeThread.participantAvatarRef, 40)}
          <div style="flex:1;min-width:0;">
            <div style="display:flex;align-items:center;gap:5px;font-weight:700;">
              <span>${esc(activeThread.participantName)}</span>
              ${activeThread.participantVerified ? verifiedBadgeHtml(15) : ""}
            </div>
            <div style="display:flex;align-items:center;gap:6px;font-size:0.74rem;color:var(--crimson-primary);">
              <span>${esc(activeThread.participantHandle)}</span>
              ${copyUsernameBtnHtml(activeThread.participantHandle)}
            </div>
          </div>
          <button class="icon-circle-btn" data-action="start-call" data-video="false" aria-label="Start Audio Call">
            ${icon("phone", 20, "#1877F2")}
          </button>
          <button class="icon-circle-btn" style="background:#E7F3FF;border-color:rgba(24,119,242,0.4);" data-action="start-call" data-video="true" aria-label="Start Video Call">
            ${icon("video", 20, "#1877F2")}
          </button>
        </div>

        <div class="messages-scroll" id="messages-scroll-box">
          ${!messages.length
            ? `<div style="margin:auto;text-align:center;color:var(--text-muted);font-size:0.9rem;max-width:300px;">
                Say hello to ${esc(activeThread.participantName)}, send photos, files, a voice note, or start an audio/video call.
              </div>`
            : messages.map((msg) => {
                const isMe = msg.senderId === activeUser.id;
                if (msg.messageType === "CALL") {
                  const isVid = (msg.text || "").toLowerCase().includes("video");
                  return `<div class="msg-row center">
                    <span class="call-log-pill">${icon(isVid ? "video" : "phone", 15, "#1877F2")} <span>${esc(msg.text)} • ${esc(msg.timestamp)}</span></span>
                  </div>`;
                }
                if (msg.messageType === "IMAGE") {
                  const imgSrc = resolveMediaSrc(msg.attachmentRef);
                  return `<div class="msg-row ${isMe ? "me" : "them"}">
                    <div class="image-msg-bubble ${isMe ? "me" : "them"}">
                      ${imgSrc ? `<img src="${esc(imgSrc)}" alt="${esc(msg.attachmentName || "Shared photo")}" />` : `<div style="padding:18px;text-align:center;color:var(--text-muted);font-size:0.82rem;">${icon("image", 24, "#1877F2")}<div style="margin-top:4px;">${esc(msg.attachmentName || "Photo")}</div></div>`}
                      <div class="image-msg-meta">
                        <span>${esc(msg.attachmentName || "Photo")}</span>
                        <span>${esc(msg.timestamp)}</span>
                      </div>
                    </div>
                  </div>`;
                }
                if (msg.messageType === "FILE") {
                  const fileSrc = resolveMediaSrc(msg.attachmentRef);
                  const inner = `
                    <span class="file-msg-icon">${icon("fileDoc", 20, isMe ? "#FFFFFF" : "#1877F2")}</span>
                    <span style="flex:1;min-width:0;">
                      <div style="font-weight:700;font-size:0.86rem;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(msg.attachmentName || msg.text || "Attachment")}</div>
                      <div style="font-size:0.72rem;opacity:0.82;">${fileSrc ? "Tap to download • " : ""}${esc(msg.timestamp)}</div>
                    </span>
                  `;
                  return `<div class="msg-row ${isMe ? "me" : "them"}">
                    ${fileSrc
                      ? `<a class="file-msg-bubble ${isMe ? "me" : "them"}" href="${esc(fileSrc)}" download="${esc(msg.attachmentName || "file")}">${inner}</a>`
                      : `<div class="file-msg-bubble ${isMe ? "me" : "them"}">${inner}</div>`
                    }
                  </div>`;
                }
                if (msg.messageType === "VOICE") {
                  const isPlaying = ui.playingVoiceId === msg.id;
                  const heights = [45, 85, 60, 100, 70, 40, 90, 55, 80, 50];
                  return `<div class="msg-row ${isMe ? "me" : "them"}">
                    <button class="voice-bubble ${isPlaying ? "playing" : ""}" data-action="toggle-voice-play" data-msg-id="${esc(msg.id)}">
                      <span style="width:38px;height:38px;border-radius:50%;background:#1877F2;display:flex;align-items:center;justify-content:center;flex-shrink:0;">
                        ${icon(isPlaying ? "pause" : "play", 20, "#FFFFFF")}
                      </span>
                      <span style="flex:1;">
                        <span class="voice-wave-bars">
                          ${heights.map((h) => `<span style="height:${Math.round(18 * (h / 100))}px;"></span>`).join("")}
                        </span>
                        <span style="display:flex;justify-content:space-between;font-size:0.72rem;margin-top:4px;">
                          <strong style="color:var(--crimson-primary);">${formatDurationMmSs(msg.voiceDurationSec || 1)}</strong>
                          <span style="color:var(--text-muted);">${esc(msg.timestamp)}</span>
                        </span>
                      </span>
                    </button>
                  </div>`;
                }
                return `<div class="msg-row ${isMe ? "me" : "them"}">
                  <div class="text-bubble ${isMe ? "me" : "them"}">
                    <div>${esc(msg.text)}</div>
                    <span class="bubble-time">${esc(msg.timestamp)}</span>
                  </div>
                </div>`;
              }).join("")
          }
        </div>

        ${ui.isRecordingVoice ? `
          <div class="chat-composer">
            <button class="icon-circle-btn" data-action="cancel-voice" aria-label="Cancel voice recording">${icon("close", 18, "#65676B")}</button>
            <div style="flex:1;background:var(--slate-card);border:1px solid rgba(24,119,242,0.55);border-radius:16px;padding:12px 14px;display:flex;align-items:center;gap:10px;">
              <span style="width:10px;height:10px;border-radius:50%;background:var(--rose-error);display:inline-block;"></span>
              <strong style="font-size:0.9rem;">${ui.isMicHardware ? "Recording" : "Voice Clip"} ${formatDurationMmSs(ui.recordingSeconds)}</strong>
            </div>
            <button class="btn-primary-crimson" style="min-height:48px;" data-action="stop-send-voice">
              ${icon("stop", 16, "#FFFFFF")}
              <span>Send</span>
            </button>
          </div>
        ` : `
          <form class="chat-composer" data-form="send-message">
            <label class="icon-circle-btn chat-attach-label" style="border-color:rgba(24,119,242,0.35);" title="Send photo" aria-label="Send photo">
              ${icon("image", 19, "#1877F2")}
              <input id="chat-photo-file" type="file" accept="image/*" style="display:none;" />
            </label>
            <label class="icon-circle-btn chat-attach-label" style="border-color:rgba(24,119,242,0.35);" title="Send file" aria-label="Send file">
              ${icon("attachFile", 19, "#1877F2")}
              <input id="chat-doc-file" type="file" style="display:none;" />
            </label>
            <button type="button" class="icon-circle-btn" style="border-color:rgba(24,119,242,0.4);" data-action="start-voice" aria-label="Record voice message">
              ${icon("mic", 19, "#1877F2")}
            </button>
            <div class="input-wrap" style="flex:1;min-height:46px;">
              <input id="chat-message-input" name="message" type="text" placeholder="Write a message..." autocomplete="off" />
            </div>
            <button type="submit" class="btn-primary-crimson" style="min-height:46px;padding:0 16px;" aria-label="Send message">
              ${icon("send", 18, "#FFFFFF")}
            </button>
          </form>
        `}
      </div>
    `;
  }

  const msgQ = String(ui.msgSearchQuery || "").trim();
  const msgQLow = msgQ.toLowerCase();
  const normalizedHandleQ = msgQ ? (msgQ.startsWith("@") ? msgQ.replace(/\s+/g, "") : `@${msgQ.replace(/\s+/g, "")}`) : "";
  const filteredChats = msgQLow
    ? userChats.filter(
        (c) => c.participantName.toLowerCase().includes(msgQLow) || c.participantHandle.toLowerCase().includes(msgQLow)
      )
    : userChats;
  const matchedUsers = msgQLow
    ? Object.values(store.users).filter(
        (u) => u.fullName.toLowerCase().includes(msgQLow) || u.username.toLowerCase().includes(msgQLow)
      )
    : [];

  return `
    <div class="screen-container">
      <header class="home-top-bar" style="padding-bottom:12px;">
        <div class="section-header" style="padding:0;">
          <h1>Messages</h1>
          <p>Text, Photos, Files, Voice &amp; Calls</p>
        </div>
        <button class="create-pill-btn" data-action="open-new-chat">
          ${icon("addChat", 18, "#FFFFFF")}
          <span>New Chat</span>
        </button>
      </header>

      <div class="search-bar-wrap" style="margin-bottom:12px;">
        ${icon("search", 20, "#1877F2")}
        <input id="messages-search-input" type="search" placeholder="Search @username to open chat directly..." value="${esc(ui.msgSearchQuery || "")}" />
        ${msgQ ? `<button type="button" data-action="clear-msg-search" aria-label="Clear message search">${icon("close", 18, "#65676B")}</button>` : ""}
      </div>

      ${msgQ ? `
        <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:12px;">
          <button type="button" class="direct-chat-card" data-action="start-chat-direct" data-query="${esc(normalizedHandleQ)}" data-testid="messages-direct-open-btn">
            <div style="display:flex;align-items:center;gap:10px;min-width:0;">
              <span style="width:38px;height:38px;border-radius:50%;background:#1877F2;display:flex;align-items:center;justify-content:center;flex-shrink:0;">
                ${icon("messages", 18, "#FFFFFF")}
              </span>
              <div style="min-width:0;">
                <div style="font-weight:700;font-size:0.9rem;color:#050505;">Open chat with ${esc(normalizedHandleQ)}</div>
                <div style="font-size:0.75rem;color:#0A66C2;">Tap to message, send photos/files, or call</div>
              </div>
            </div>
            ${icon("forward", 18, "#1877F2")}
          </button>

          ${matchedUsers.length ? `
            <div class="matching-users-card">
              <div style="font-size:0.78rem;font-weight:700;color:var(--amber-secondary);">Matching Profiles</div>
              ${matchedUsers.slice(0, 5).map((m) => `
                <div class="matching-user-row">
                  <div style="display:flex;align-items:center;gap:10px;min-width:0;">
                    ${avatarHtml(m.fullName, m.avatarRef, 36)}
                    <div style="min-width:0;">
                      <div style="display:flex;align-items:center;gap:4px;font-weight:700;font-size:0.88rem;">
                        <span>${esc(m.fullName)}</span>
                        ${m.isVerified ? verifiedBadgeHtml(14) : ""}
                      </div>
                      <div style="display:flex;align-items:center;gap:5px;font-size:0.74rem;color:var(--text-muted);">
                        <span>${esc(m.username)}</span>
                        ${copyUsernameBtnHtml(m.username)}
                      </div>
                    </div>
                  </div>
                  <button class="btn-outline-crimson" style="min-height:36px;padding:0 12px;" data-action="start-chat-direct" data-query="${esc(m.username)}">Chat</button>
                </div>
              `).join("")}
            </div>
          ` : ""}
        </div>
      ` : ""}

      ${!filteredChats.length && !msgQ
        ? emptyStateHtml(
            "No conversations yet",
            "Paste or search a @username above to start chatting with text, photos, files, voice notes, or audio/video calls.",
            "Start Messaging",
            "open-new-chat"
          )
        : `<div class="feed-list">
            ${filteredChats.map((thread) => {
              const msgs = store.chatMessages[thread.id] || [];
              const lastMsg = msgs[msgs.length - 1];
              return `
                <button class="chat-thread-card" data-action="open-chat" data-chat-id="${esc(thread.id)}">
                  ${avatarHtml(thread.participantName, thread.participantAvatarRef, 48)}
                  <div style="flex:1;min-width:0;">
                    <div style="display:flex;align-items:center;gap:5px;">
                      <strong style="font-size:0.98rem;">${esc(thread.participantName)}</strong>
                      ${thread.participantVerified ? verifiedBadgeHtml(15) : ""}
                      <span style="margin-left:auto;font-size:0.74rem;color:var(--text-muted);">${esc(lastMsg?.timestamp || "")}</span>
                    </div>
                    <div style="font-size:0.76rem;color:var(--crimson-primary);margin-top:1px;">${esc(thread.participantHandle)}</div>
                    <div style="font-size:0.86rem;color:var(--text-secondary);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;margin-top:2px;">
                      ${esc(thread.lastMessagePreview || "Tap to chat, send photos/files, voice note, or call")}
                    </div>
                  </div>
                </button>
              `;
            }).join("")}
          </div>`
      }
    </div>
  `;
}

function renderCompletionChecklistHtml(completion) {
  return `
    <div class="completion-card ${completion.isComplete ? "done" : ""}" data-testid="profile-completion-card">
      <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;">
        <div style="display:flex;align-items:center;gap:8px;">
          ${icon("verified", 20, completion.isComplete ? "#42B72A" : "#1877F2")}
          <div>
            <div style="font-weight:700;font-size:0.9rem;">
              ${completion.isComplete ? "Blue Verified Badge Unlocked!" : `Profile Setup: ${completion.percent}%`}
            </div>
            <div style="font-size:0.74rem;color:var(--text-secondary);">
              ${completion.isComplete
                ? "Your profile is 100% complete — badge active automatically."
                : `${completion.completedCount}/${completion.totalCount} completed — finish all to auto-unlock Blue Verified Badge`}
            </div>
          </div>
        </div>
        ${!completion.isComplete ? `
          <button type="button" class="insights-mini-btn" style="padding:6px 10px;" data-action="open-edit-profile">Complete</button>
        ` : ""}
      </div>
      <div class="completion-progress-track">
        <div class="completion-progress-fill" style="width:${completion.percent}%;"></div>
      </div>
      <div class="completion-checklist">
        ${completion.items.map((item) => `
          <div class="completion-item ${item.done ? "checked" : ""}">
            ${icon(item.done ? "check" : "circleOutline", 14, item.done ? "#42B72A" : "#8A8D91")}
            <span>${esc(item.label)}</span>
          </div>
        `).join("")}
      </div>
    </div>
  `;
}

function renderProfileScreen(store, ui, activeUser) {
  const myPosts = store.posts.filter((p) => p.creator.id === activeUser.id && (p.type === "PHOTO" || p.type === "TEXT"));
  const myReels = store.posts.filter((p) => p.creator.id === activeUser.id && p.type === "REEL");
  const myLongVideos = store.posts.filter((p) => p.creator.id === activeUser.id && p.type === "LONG_VIDEO");
  const totalCount = store.posts.filter((p) => p.creator.id === activeUser.id).length;
  const bannerSrc = resolveMediaSrc(activeUser.coverBannerRef);
  const completion = computeProfileCompletion(activeUser);

  const displayed = ui.profileTab === 0 ? myPosts : ui.profileTab === 1 ? myReels : myLongVideos;
  const tabLabels = [
    `Posts (${myPosts.length})`,
    `Reels (${myReels.length})`,
    `Videos (${myLongVideos.length})`
  ];

  return `
    <div>
      <div class="profile-banner">
        ${bannerSrc ? `<img src="${esc(bannerSrc)}" alt="Cover banner" />` : ""}
        <div class="profile-banner-overlay"></div>
        <div class="profile-banner-actions">
          <button class="profile-logout-btn" data-action="open-settings" data-testid="profile-settings-btn" aria-label="Settings and privacy" title="Settings & Privacy">
            ${icon("settings", 20, "#1877F2")}
          </button>
          <button class="profile-logout-btn" data-action="logout" aria-label="Log out" title="Log out">
            ${icon("logout", 20, "#E41E3F")}
          </button>
        </div>
      </div>

      <div class="screen-container" style="padding-top:0;">
        <div class="profile-header-body" style="padding-left:0;padding-right:0;">
          <div class="profile-avatar-row">
            <div class="profile-avatar-ring">
              ${avatarHtml(activeUser.fullName, activeUser.avatarRef, 84)}
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;justify-content:flex-end;">
              <button class="btn-primary-crimson" style="min-height:44px;padding:0 14px;font-size:0.88rem;" data-action="open-edit-profile">
                ${icon("edit", 16, "#FFFFFF")}
                <span>Edit Profile</span>
              </button>
            </div>
          </div>

          <div style="margin-top:12px;">
            <div style="display:flex;align-items:center;gap:6px;">
              <h1 style="margin:0;font-family:var(--font-display);font-size:1.45rem;">${esc(activeUser.fullName)}</h1>
              ${activeUser.isVerified ? verifiedBadgeHtml(20) : ""}
            </div>
            <div style="display:flex;align-items:center;gap:8px;margin-top:4px;flex-wrap:wrap;">
              <span style="font-size:0.9rem;font-weight:600;color:var(--crimson-primary);">${esc(activeUser.username)}</span>
              ${copyUsernameBtnHtml(activeUser.username)}
              ${activeUser.isPhoneVerified ? `<span style="padding:2px 8px;border-radius:999px;background:rgba(66,183,42,0.14);color:#2D8A1A;font-size:0.72rem;font-weight:600;">Phone Verified</span>` : ""}
              ${activeUser.isVerified ? `<span style="padding:2px 8px;border-radius:999px;background:#E7F3FF;color:#1877F2;font-size:0.72rem;font-weight:700;">Verified Creator</span>` : ""}
            </div>
            <p style="margin:10px 0 0;font-size:0.9rem;color:${activeUser.bio ? "var(--text-secondary)" : "var(--text-muted)"};">
              ${esc(activeUser.bio || "No bio yet. Tap Edit Profile to complete your setup and unlock the Blue Verified Badge.")}
            </p>
          </div>

          <div class="profile-info-list">
            <button type="button" class="privacy-pill-btn ${activeUser.isPrivateAccount ? "private" : ""}" data-action="open-settings">
              ${icon(activeUser.isPrivateAccount ? "lock" : "globe", 13, activeUser.isPrivateAccount ? "#92400E" : "#0A66C2")}
              <span>${activeUser.isPrivateAccount ? "Private Account" : "Public Account"} • Personal info hidden</span>
            </button>
          </div>

          <div class="profile-stats-grid">
            <div class="stat-card"><div class="val">${formatCompactCount(activeUser.followersCount || 0)}</div><div class="lbl">Followers</div></div>
            <div class="stat-card"><div class="val">${formatCompactCount(activeUser.followingCount || 0)}</div><div class="lbl">Following</div></div>
            <div class="stat-card"><div class="val">${formatCompactCount(totalCount)}</div><div class="lbl">Posts</div></div>
          </div>
        </div>
      </div>

      <div class="profile-tabs">
        ${tabLabels.map((lbl, idx) => `
          <button class="profile-tab ${ui.profileTab === idx ? "active" : ""}" data-action="select-profile-tab" data-index="${idx}">${lbl}</button>
        `).join("")}
      </div>

      <div class="screen-container">
        ${!displayed.length
          ? `<div style="text-align:center;padding:40px 16px;">
              ${icon("videos", 36, "#1877F2")}
              <h3 style="margin:8px 0 4px;">No ${["Posts", "Reels", "Long Videos"][ui.profileTab]} yet</h3>
              <p style="margin:0;color:var(--text-secondary);font-size:0.88rem;">Create content from the Home tab to see it here.</p>
            </div>`
          : `<div class="feed-list">
              ${displayed.map((item) => {
                if (ui.profileTab === 0) return renderFeedCard(item, activeUser, null, ui.openMenuPostId);
                if (ui.profileTab === 1) {
                  return `
                    <article class="feed-card" style="flex-direction:row;align-items:center;gap:12px;cursor:pointer;" data-action="select-tab" data-tab="REELS">
                      <div style="width:82px;height:104px;border-radius:12px;background:#0E1B33;display:flex;align-items:center;justify-content:center;position:relative;flex-shrink:0;">
                        ${icon("play", 28, "#FFFFFF")}
                        <span class="duration-badge" style="bottom:5px;right:5px;padding:2px 5px;font-size:0.68rem;">${esc(item.durationText || "0:30")}</span>
                      </div>
                      <div style="flex:1;min-width:0;display:flex;flex-direction:column;gap:6px;">
                        ${item.promotionInfo ? promotedBadgeHtml(item.promotionInfo) : ""}
                        <strong>${esc(item.title || "Vibness Reel")}</strong>
                        ${item.caption ? `<p class="post-caption">${esc(item.caption)}</p>` : ""}
                        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
                          <span style="font-size:0.76rem;color:var(--text-muted);">${formatCompactCount(Math.max(1, item.viewsCount || 1))} views • ${formatCompactCount((item.likedByUserIds || []).length)} likes</span>
                          <button class="promote-btn" style="min-height:30px;padding:0 10px;" data-action="open-promote" data-post-id="${esc(item.id)}">${item.promotionInfo ? "Promoted" : "Boost"}</button>
                        </div>
                      </div>
                    </article>
                  `;
                }
                return renderLongVideoCard(item, activeUser.id);
              }).join("")}
            </div>`
        }
      </div>
    </div>
  `;
}

export function renderStoryViewer(stories, ui, activeUser) {
  const activeStories = (stories || []).filter((s) => !s.expiresAtMillis || s.expiresAtMillis > Date.now());
  if (ui.activeStoryIndex === null || ui.activeStoryIndex < 0 || !activeStories[ui.activeStoryIndex]) return "";
  const story = activeStories[ui.activeStoryIndex];
  const mediaSrc = resolveMediaSrc(story.mediaRef);
  const themeBg = STORY_THEMES[story.themeIndex % STORY_THEMES.length] || STORY_THEMES[0];
  const isOwner = story.creatorId === activeUser?.id;

  return `
    <div class="story-viewer-overlay" style="background:${themeBg};" role="dialog" aria-modal="true" aria-label="Story viewer">
      ${mediaSrc ? `<img class="story-viewer-media" src="${esc(mediaSrc)}" alt="Story" />` : ""}
      <div class="story-viewer-scrim"></div>

      <div style="position:relative;z-index:3;">
        <div class="story-progress-row">
          ${activeStories.map((_, idx) => `
            <div class="story-progress-track">
              <div class="story-progress-fill" style="width:${idx < ui.activeStoryIndex ? 100 : idx === ui.activeStoryIndex ? 65 : 0}%;"></div>
            </div>
          `).join("")}
        </div>
        <div style="display:flex;align-items:center;gap:10px;">
          ${avatarHtml(story.creatorName, story.creatorAvatarRef, 38)}
          <div style="flex:1;">
            <div style="display:flex;align-items:center;gap:4px;font-weight:700;font-size:0.92rem;color:#FFFFFF;">
              <span>${esc(story.creatorName)}</span>
              ${story.creatorVerified ? icon("verified", 14, "#60A5FA") : ""}
            </div>
            <div style="font-size:0.74rem;color:rgba(255,255,255,0.85);">${esc(story.createdAt || "Just now")} • ${formatCompactCount((story.viewerIds || []).length || 1)} views</div>
          </div>
          ${isOwner ? `
            <button class="icon-circle-btn" style="background:rgba(0,0,0,0.45);border-color:rgba(255,255,255,0.28);" data-action="delete-story" data-story-id="${esc(story.id)}" aria-label="Delete story">
              ${icon("trash", 18, "#FF6B81")}
            </button>
          ` : ""}
          <button class="icon-circle-btn" style="background:rgba(0,0,0,0.45);border-color:rgba(255,255,255,0.28);" data-action="close-story-viewer" aria-label="Close story">
            ${icon("close", 18, "#FFFFFF")}
          </button>
        </div>
      </div>

      ${!mediaSrc && story.text ? `
        <div style="position:relative;z-index:1;margin:auto;max-width:420px;text-align:center;font-family:var(--font-display);font-size:1.75rem;font-weight:700;line-height:1.35;color:#FFFFFF;padding:20px;">
          ${esc(story.text)}
        </div>
      ` : `<div></div>`}

      <div class="story-nav-zones">
        <button data-action="story-prev" aria-label="Previous story" style="background:transparent;"></button>
        <button data-action="story-next" aria-label="Next story" style="background:transparent;"></button>
      </div>

      ${mediaSrc && story.text ? `
        <div style="position:relative;z-index:3;text-align:center;font-size:1rem;font-weight:600;color:#FFFFFF;padding:10px 14px;border-radius:12px;background:rgba(0,0,0,0.45);">
          ${esc(story.text)}
        </div>
      ` : `<div style="position:relative;z-index:3;text-align:center;font-size:0.78rem;color:rgba(255,255,255,0.8);">Tap left / right to navigate stories</div>`}
    </div>
  `;
}

function renderAnalyticsDashboardScreen(store, ui, activeUser) {
  return `<div class="screen-container">${renderAnalyticsDashboardInner(store, ui, activeUser, true)}</div>`;
}

function renderAnalyticsDashboardModal(store, ui, activeUser) {
  return `
    <div class="modal-backdrop" data-action="close-modal-backdrop">
      <div class="modal-sheet fullscreen" role="dialog" aria-modal="true" aria-label="Creator Analytics Dashboard">
        ${renderAnalyticsDashboardInner(store, ui, activeUser, false)}
      </div>
    </div>
  `;
}

function renderAnalyticsDashboardInner(store, ui, activeUser, isEmbedded) {
  const filter = ui.analyticsFilter || "ALL";
  const allMyPosts = store.posts.filter((p) => p.creator.id === activeUser.id);
  const myStories = (store.stories || []).filter((s) => s.creatorId === activeUser.id && (!s.expiresAtMillis || s.expiresAtMillis > Date.now()));
  const filteredPosts = filter === "ALL" || filter === "STORIES"
    ? allMyPosts
    : allMyPosts.filter((p) => p.type === filter);

  const totalViews = allMyPosts.reduce((s, p) => s + Math.max(1, p.viewsCount || 1), 0);
  const totalLikes = allMyPosts.reduce((s, p) => s + (p.likedByUserIds || []).length, 0);
  const totalComments = allMyPosts.reduce((s, p) => s + (p.comments || []).length, 0);
  const totalShares = allMyPosts.reduce((s, p) => s + (p.sharesCount || 0), 0);
  const totalEngagement = totalLikes + totalComments + totalShares;
  const engRate = totalViews > 0 ? Math.min(100, Math.round((totalEngagement / totalViews) * 1000) / 10) : 0;
  const storyViews = myStories.reduce((s, st) => s + Math.max(1, (st.viewerIds || []).length || 1), 0);
  const promotedCount = allMyPosts.filter((p) => !!p.promotionInfo).length;
  const completion = computeProfileCompletion(activeUser);

  const breakdownTypes = [
    { id: "PHOTO", label: "Photos" },
    { id: "TEXT", label: "Text Posts" },
    { id: "REEL", label: "Reels" },
    { id: "LONG_VIDEO", label: "Long Videos" }
  ].map((t) => {
    const items = allMyPosts.filter((p) => p.type === t.id);
    const views = items.reduce((s, p) => s + Math.max(1, p.viewsCount || 1), 0);
    return { ...t, count: items.length, views };
  });
  const maxViews = Math.max(1, ...breakdownTypes.map((b) => b.views));

  return `
    <div style="display:flex;flex-direction:column;gap:14px;">
      <div class="modal-header">
        <div style="display:flex;align-items:center;gap:10px;">
          <span style="width:40px;height:40px;border-radius:12px;background:#E7F3FF;display:flex;align-items:center;justify-content:center;">
            ${icon("barChart", 22, "#1877F2")}
          </span>
          <div>
            <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
              <h2>Analytics Dashboard</h2>
              ${activeUser.autoEngagementEnabled !== false ? `<span class="demo-growth-pill">${icon("trending", 12, "#0A66C2")} Includes Demo Auto-Growth</span>` : ""}
            </div>
            <div style="font-size:0.76rem;color:var(--text-secondary);">Live post views, likes, comments &amp; story reach</div>
          </div>
        </div>
        ${isEmbedded ? "" : `<button class="icon-circle-btn" style="width:38px;height:38px;" data-action="close-modal" aria-label="Close dashboard">${icon("close", 18, "#4B4F56")}</button>`}
      </div>

        <div class="kpi-grid">
          <div class="kpi-card"><span class="kpi-val">${formatCompactCount(totalViews)}</span><span class="kpi-lbl">Total Post Views</span></div>
          <div class="kpi-card"><span class="kpi-val">${formatCompactCount(totalLikes)}</span><span class="kpi-lbl">Total Likes</span></div>
          <div class="kpi-card"><span class="kpi-val">${formatCompactCount(totalComments)}</span><span class="kpi-lbl">Total Comments</span></div>
          <div class="kpi-card"><span class="kpi-val">${formatCompactCount(totalShares)}</span><span class="kpi-lbl">Total Shares</span></div>
          <div class="kpi-card"><span class="kpi-val">${formatCompactCount(storyViews)}</span><span class="kpi-lbl">Story Views (${myStories.length})</span></div>
          <div class="kpi-card"><span class="kpi-val">${promotedCount}</span><span class="kpi-lbl">Boosted Posts</span></div>
        </div>

        <div class="summary-card">
          <div class="summary-row">
            <span class="k" style="color:var(--text-primary);font-weight:700;">Engagement Rate</span>
            <span class="v" style="color:var(--crimson-primary);">${engRate}%</span>
          </div>
          <div class="breakdown-bar-track">
            <div class="breakdown-bar-fill" style="width:${engRate}%;"></div>
          </div>
          <div style="font-size:0.76rem;color:var(--text-muted);">${totalEngagement} interactions across ${allMyPosts.length} posts</div>
        </div>

        <div class="summary-card">
          <strong style="font-size:0.9rem;">Views by Content Type</strong>
          ${breakdownTypes.map((b) => `
            <div class="breakdown-row">
              <div class="summary-row" style="font-size:0.8rem;">
                <span class="k" style="color:var(--text-secondary);font-weight:600;">${b.label} (${b.count})</span>
                <span class="v">${formatCompactCount(b.views)} views</span>
              </div>
              <div class="breakdown-bar-track">
                <div class="breakdown-bar-fill" style="width:${Math.round((b.views / maxViews) * 100)}%;"></div>
              </div>
            </div>
          `).join("")}
        </div>

        <div class="summary-card" style="background:${activeUser.isVerified ? "#F4FBF2" : "#E7F3FF"};border-color:${activeUser.isVerified ? "rgba(66,183,42,0.5)" : "rgba(24,119,242,0.4)"};">
          <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap;">
            <div style="display:flex;align-items:center;gap:8px;">
              ${icon("verified", 22, activeUser.isVerified ? "#42B72A" : "#1877F2")}
              <div>
                <div style="font-weight:700;font-size:0.9rem;">Auto Blue Verified Badge</div>
                <div style="font-size:0.76rem;color:var(--text-secondary);">
                  ${activeUser.isVerified
                    ? "Active — your profile is verified across Vibness."
                    : `Profile is ${completion.percent}% complete — finish setup to unlock automatically.`}
                </div>
              </div>
            </div>
            ${!activeUser.isVerified ? `
              <button class="btn-primary-crimson" style="min-height:40px;padding:0 14px;font-size:0.84rem;" data-action="open-edit-profile">Complete Profile</button>
            ` : ""}
          </div>
        </div>

        <div class="chip-scroll-row">
          ${[
            { id: "ALL", label: "All" },
            { id: "PHOTO", label: "Photos" },
            { id: "TEXT", label: "Text" },
            { id: "REEL", label: "Reels" },
            { id: "LONG_VIDEO", label: "Videos" },
            { id: "STORIES", label: `Stories (${myStories.length})` }
          ].map((f) => `
            <button class="filter-chip ${filter === f.id ? "active-crimson" : ""}" data-action="analytics-filter" data-filter="${f.id}">${f.label}</button>
          `).join("")}
        </div>

        ${filter === "STORIES" ? (
          !myStories.length
            ? `<div style="text-align:center;padding:24px;color:var(--text-muted);">No active 24h stories yet.</div>`
            : `<div style="display:flex;flex-direction:column;gap:8px;">
                ${myStories.map((st) => `
                  <div class="summary-card" style="flex-direction:row;align-items:center;justify-content:space-between;padding:12px;">
                    <div>
                      <div style="font-weight:700;font-size:0.88rem;">${esc(st.text || "Photo Story")}</div>
                      <div style="font-size:0.75rem;color:var(--text-muted);">${esc(st.createdAt || "Just now")}</div>
                    </div>
                    <span class="insights-mini-btn">${icon("eye", 13, "#1877F2")} ${formatCompactCount((st.viewerIds || []).length || 1)} views</span>
                  </div>
                `).join("")}
              </div>`
        ) : (
          !filteredPosts.length
            ? `<div style="text-align:center;padding:24px;color:var(--text-muted);">No posts in this category yet.</div>`
            : `<div style="display:flex;flex-direction:column;gap:10px;">
                ${filteredPosts.map((p) => {
                  const v = Math.max(1, p.viewsCount || 1);
                  const l = (p.likedByUserIds || []).length;
                  const c = (p.comments || []).length;
                  const sh = p.sharesCount || 0;
                  return `
                    <div class="summary-card" style="padding:12px;">
                      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
                        <strong style="font-size:0.9rem;">${esc((p.title || p.caption || "Vibness Post").slice(0, 48))}</strong>
                        <button class="promote-btn ${p.promotionInfo ? "promoted" : ""}" style="min-height:32px;padding:0 10px;font-size:0.76rem;" data-action="open-promote" data-post-id="${esc(p.id)}">
                          ${p.promotionInfo ? "Promoted" : "Boost"}
                        </button>
                      </div>
                      <div class="post-metrics-values" style="font-size:0.76rem;color:var(--text-secondary);">
                        <span>${icon("eye", 13, "#1877F2")} ${formatCompactCount(v)} views</span>
                        <span>• ${formatCompactCount(l)} likes</span>
                        <span>• ${formatCompactCount(c)} comments</span>
                        <span>• ${formatCompactCount(sh)} shares</span>
                      </div>
                    </div>
                  `;
                }).join("")}
              </div>`
        )}
    </div>
  `;
}

export function renderModal(store, ui, activeUser) {
  if (!activeUser) return "";

  if (ui.modal === "ANALYTICS") {
    return renderAnalyticsDashboardModal(store, ui, activeUser);
  }

  if (ui.modal === "SETTINGS") {
    const completion = computeProfileCompletion(activeUser);
    const isPrivate = !!activeUser.isPrivateAccount;
    const autoEng = activeUser.autoEngagementEnabled !== false;
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet fullscreen" role="dialog" aria-modal="true" aria-label="Settings and Privacy">
          <div class="modal-header">
            <div style="display:flex;align-items:center;gap:10px;">
              <span style="width:40px;height:40px;border-radius:12px;background:#E7F3FF;display:flex;align-items:center;justify-content:center;">
                ${icon("settings", 22, "#1877F2")}
              </span>
              <div>
                <h2>Settings &amp; Privacy</h2>
                <div style="font-size:0.76rem;color:var(--text-secondary);">Manage account security, privacy &amp; preferences</div>
              </div>
            </div>
            <button class="icon-circle-btn" style="width:38px;height:38px;" data-action="close-modal" aria-label="Close settings">${icon("close", 18, "#4B4F56")}</button>
          </div>

          <div class="settings-section">
            <div class="settings-section-title">${icon(isPrivate ? "lock" : "globe", 18, "#1877F2")} Account Privacy</div>
            <div class="settings-row">
              <div>
                <div style="font-weight:700;font-size:0.9rem;">${isPrivate ? "Private Account" : "Public Account"}</div>
                <div style="font-size:0.76rem;color:var(--text-secondary);">
                  ${isPrivate ? "Only approved followers can see your posts." : "Anyone on Vibness can view your public posts."}
                </div>
              </div>
              <button type="button" class="settings-toggle-btn ${isPrivate ? "on" : ""}" data-action="toggle-privacy" data-testid="settings-privacy-toggle" role="switch" aria-checked="${isPrivate}" aria-label="Toggle Private Account">
                <span class="settings-toggle-thumb"></span>
              </button>
            </div>
          </div>

          <div class="settings-section">
            <div class="settings-section-title">${icon("trending", 18, "#1877F2")} Auto Engagement (Demo)</div>
            <div class="settings-row">
              <div>
                <div style="font-weight:700;font-size:0.9rem;">Simulate Organic Growth</div>
                <div style="font-size:0.76rem;color:var(--text-secondary);">
                  Gradually adds demo views, likes, comments &amp; slow follower growth on your posts.
                </div>
              </div>
              <button type="button" class="settings-toggle-btn ${autoEng ? "on" : ""}" data-action="toggle-auto-engagement" data-testid="settings-auto-engagement-toggle" role="switch" aria-checked="${autoEng}" aria-label="Toggle Auto Engagement Demo">
                <span class="settings-toggle-thumb"></span>
              </button>
            </div>
          </div>

          <form class="settings-section" data-form="change-password">
            <div class="settings-section-title">${icon("lock", 18, "#1877F2")} Change Password</div>
            ${ui.settingsMsg ? `<div class="${ui.settingsMsg.error ? "auth-error-banner" : "otp-verified-pill"}">${esc(ui.settingsMsg.text)}</div>` : ""}
            <div class="field-group">
              <label class="field-label" for="pw-current">Current Password</label>
              <div class="input-wrap"><input id="pw-current" name="currentPassword" type="password" placeholder="Enter current password" required /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="pw-new">New Password</label>
              <div class="input-wrap"><input id="pw-new" name="newPassword" type="password" placeholder="At least 6 characters" required /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="pw-confirm">Confirm New Password</label>
              <div class="input-wrap"><input id="pw-confirm" name="confirmNewPassword" type="password" placeholder="Re-enter new password" required /></div>
            </div>
            <button type="submit" class="btn-primary-crimson">Update Password</button>
          </form>

          <div class="settings-section">
            <div class="settings-section-title">${icon("shield", 18, "#42B72A")} Private Personal Information</div>
            <div style="font-size:0.75rem;color:var(--text-secondary);">Visible only to you — hidden from your public profile and feed.</div>
            <div class="private-info-grid">
              <div class="private-info-cell"><div class="lbl">Phone</div><div class="val">${esc(activeUser.phoneNumber || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">Email</div><div class="val">${esc(activeUser.email || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">Birthday</div><div class="val">${esc(activeUser.dateOfBirth || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">Gender</div><div class="val">${esc(activeUser.gender || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">City</div><div class="val">${esc(activeUser.city || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">Hometown</div><div class="val">${esc(activeUser.hometown || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">Country</div><div class="val">${esc(activeUser.country || "—")}</div></div>
              <div class="private-info-cell"><div class="lbl">Username</div><div class="val">${esc(activeUser.username || "—")}</div></div>
            </div>
          </div>

          <div class="settings-section" style="background:${activeUser.isVerified ? "#F4FBF2" : "#E7F3FF"};border-color:${activeUser.isVerified ? "rgba(66,183,42,0.5)" : "rgba(24,119,242,0.35)"};">
            <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap;">
              <div style="display:flex;align-items:center;gap:8px;">
                ${icon("verified", 22, activeUser.isVerified ? "#42B72A" : "#1877F2")}
                <div>
                  <div style="font-weight:700;font-size:0.9rem;">Blue Verified Badge</div>
                  <div style="font-size:0.75rem;color:var(--text-secondary);">
                    ${activeUser.isVerified ? "Active — unlocked automatically!" : `${completion.percent}% complete — finish setup to unlock`}
                  </div>
                </div>
              </div>
              ${!activeUser.isVerified ? `<button type="button" class="insights-mini-btn" style="padding:7px 12px;" data-action="open-edit-profile">Edit Profile</button>` : ""}
            </div>
          </div>

          <a class="download-app-btn solid" style="width:100%;" href="${esc(VIBNESS_APK_DOWNLOAD_URL)}" target="_blank" rel="noopener">
            ${icon("download", 18, "#FFFFFF")}
            <span>Download Vibness App (APK)</span>
          </a>

          <button type="button" class="btn-outline-crimson" style="width:100%;border-color:rgba(228,30,63,0.4);color:#E41E3F;" data-action="logout">
            ${icon("logout", 18, "#E41E3F")}
            <span>Log Out</span>
          </button>
        </div>
      </div>
    `;
  }

  if (ui.modal === "CREATE_STORY") {
    const themeIdx = ui.storyDraft?.themeIndex || 0;
    const preview = ui.storyDraft?.mediaPreviewUrl;
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Add to Story (24h)</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
          </div>
          <form class="auth-form" data-form="create-story">
            <div style="height:180px;border-radius:16px;background:${STORY_THEMES[themeIdx]};position:relative;overflow:hidden;display:flex;align-items:center;justify-content:center;padding:18px;text-align:center;">
              ${preview ? `<img src="${esc(preview)}" alt="Story preview" style="position:absolute;inset:0;width:100%;height:100%;object-fit:cover;" />` : ""}
              <span style="position:relative;z-index:2;color:#FFFFFF;font-family:var(--font-display);font-weight:700;font-size:1.15rem;text-shadow:0 2px 8px rgba(0,0,0,0.45);">${esc(ui.storyDraft?.text || "Share a moment...")}</span>
            </div>
            <div class="story-theme-row">
              ${STORY_THEMES.map((grad, idx) => `
                <button type="button" class="story-theme-swatch ${themeIdx === idx ? "active" : ""}" style="background:${grad};" data-action="select-story-theme" data-index="${idx}" aria-label="Story theme ${idx + 1}"></button>
              `).join("")}
            </div>
            <div class="field-group">
              <label class="field-label" for="story-text-input">Story Text / Caption</label>
              <div class="input-wrap"><input id="story-text-input" name="storyText" type="text" placeholder="Write something for your story..." value="${esc(ui.storyDraft?.text || "")}" /></div>
            </div>
            <label class="btn-outline-crimson" style="width:100%;cursor:pointer;">
              ${icon("image", 18, "#1877F2")}
              <span>${preview ? "Change Story Photo" : "Upload Story Photo (Optional)"}</span>
              <input id="story-media-file" type="file" accept="image/*" style="display:none;" />
            </label>
            <button type="submit" class="btn-primary-crimson">Share Story</button>
          </form>
        </div>
      </div>
    `;
  }

  if (ui.modal === "CREATE_POST") {
    const t = ui.createDraft.type;
    const suggested = ["#gaming", "#comedy", "#facts", "#vlog", "#music", "#tech"];
    const mediaPreview = ui.createDraft.mediaPreviewUrl;
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Create ${esc(CONTENT_TYPES.find((c) => c.id === t)?.label || "Post")}</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
          </div>
          <div class="chip-scroll-row">
            ${CONTENT_TYPES.map((c) => `
              <button type="button" class="filter-chip ${t === c.id ? "active-crimson" : ""}" data-action="set-create-type" data-type="${c.id}">${c.label}</button>
            `).join("")}
          </div>
          <form class="auth-form" data-form="create-post">
            <div class="field-group">
              <label class="field-label" for="cp-title">${t === "REEL" || t === "LONG_VIDEO" ? `${CONTENT_TYPES.find((c) => c.id === t)?.label} Title` : "Title / Headline (Optional)"}</label>
              <div class="input-wrap"><input id="cp-title" name="title" type="text" placeholder="Catchy headline for discovery..." value="${esc(ui.createDraft.title)}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="cp-caption">${t === "TEXT" ? "Your Vibe / Caption" : "Caption / Description"}</label>
              <div class="input-wrap"><textarea id="cp-caption" name="caption" placeholder="Share what's on your mind...">${esc(ui.createDraft.caption)}</textarea></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="cp-keywords">Keywords (comma-separated topics)</label>
              <div class="input-wrap amber"><input id="cp-keywords" name="keywords" type="text" placeholder="e.g. gaming, valorant, dhaka vlog" value="${esc(ui.createDraft.keywords)}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="cp-hashtags">Hashtags (e.g. #gaming, #comedy, #facts)</label>
              <div class="input-wrap amber">${icon("tag", 17, "#1877F2")}<input id="cp-hashtags" name="hashtags" type="text" placeholder="#gaming #comedy #vlog" value="${esc(ui.createDraft.hashtags)}" /></div>
            </div>
            <div class="chip-scroll-row">
              ${suggested.map((tag) => `
                <button type="button" class="filter-chip ${ui.createDraft.hashtags.toLowerCase().includes(tag) ? "active-amber" : ""}" data-action="toggle-suggested-tag" data-tag="${tag}">${tag}</button>
              `).join("")}
            </div>
            ${t !== "TEXT" ? `
              <div>
                <label class="btn-outline-crimson" style="width:100%;cursor:pointer;">
                  ${icon("image", 18, "#1877F2")}
                  <span>${mediaPreview ? "Change Media" : t === "PHOTO" ? "Upload Photo from Device" : "Upload Video from Device"}</span>
                  <input id="cp-media-file" type="file" accept="${t === "PHOTO" ? "image/*" : "video/*"}" style="display:none;" />
                </label>
                ${mediaPreview ? `
                  <div class="summary-card" style="margin-top:8px;flex-direction:row;align-items:center;justify-content:space-between;padding:10px;">
                    <span style="color:#2D8A1A;font-size:0.85rem;font-weight:600;">Media attached &amp; ready</span>
                    <button type="button" style="color:var(--text-muted);font-size:0.84rem;" data-action="clear-create-media">Remove</button>
                  </div>
                ` : ""}
              </div>
            ` : ""}
            ${t === "REEL" || t === "LONG_VIDEO" ? `
              <div class="field-group">
                <label class="field-label" for="cp-duration">Duration (e.g. 0:30 or 08:45)</label>
                <div class="input-wrap"><input id="cp-duration" name="duration" type="text" value="${esc(ui.createDraft.duration)}" /></div>
              </div>
            ` : ""}
            <div class="field-group">
              <span class="field-label">Audience</span>
              <div class="audience-chip-row" role="radiogroup" aria-label="Post audience">
                <button type="button" class="audience-chip ${(ui.createDraft.audience || "PUBLIC") === "PUBLIC" ? "active" : ""}" data-action="set-create-audience" data-audience="PUBLIC">
                  ${icon("globe", 16, "currentColor")} <span>Public</span>
                </button>
                <button type="button" class="audience-chip ${ui.createDraft.audience === "FRIENDS" ? "active" : ""}" data-action="set-create-audience" data-audience="FRIENDS">
                  ${icon("group", 16, "currentColor")} <span>Friends</span>
                </button>
              </div>
            </div>
            <button type="submit" class="btn-primary-crimson">Publish ${esc(CONTENT_TYPES.find((c) => c.id === t)?.label || "Post")}</button>
          </form>
        </div>
      </div>
    `;
  }

  if (ui.modal === "EDIT_PROFILE") {
    const d = ui.editProfileDraft;
    const avatarSrc = d.avatarPreviewUrl || resolveMediaSrc(d.avatarRef);
    const bannerSrc = d.bannerPreviewUrl || resolveMediaSrc(d.bannerRef);
    const draftCompletion = computeProfileCompletion({
      ...activeUser,
      ...d,
      avatarRef: avatarSrc || d.avatarRef,
      coverBannerRef: bannerSrc || d.bannerRef
    });
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Edit Profile</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
          </div>

          <form class="auth-form" data-form="edit-profile">
            ${renderCompletionChecklistHtml(draftCompletion)}

            <div class="field-group">
              <span class="field-label">Cover Banner</span>
              <label style="height:100px;border-radius:16px;border:1px solid var(--slate-border);overflow:hidden;position:relative;display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#1877F2,#0A66C2);cursor:pointer;">
                ${bannerSrc ? `<img src="${esc(bannerSrc)}" alt="Banner preview" style="position:absolute;inset:0;width:100%;height:100%;object-fit:cover;" />` : ""}
                <span style="position:relative;z-index:1;background:rgba(0,0,0,0.58);color:#FFFFFF;padding:6px 12px;border-radius:10px;font-size:0.82rem;font-weight:600;display:inline-flex;align-items:center;gap:6px;">
                  ${icon("image", 16, "#FFFFFF")} Upload Cover Banner
                </span>
                <input id="ep-banner-file" type="file" accept="image/*" style="display:none;" />
              </label>
            </div>

            <div style="display:flex;align-items:center;gap:12px;">
              ${avatarHtml(d.fullName || activeUser.fullName, avatarSrc || d.avatarRef, 60)}
              <label class="btn-outline-crimson" style="cursor:pointer;">
                <span>Change Profile Photo</span>
                <input id="ep-avatar-file" type="file" accept="image/*" style="display:none;" />
              </label>
              ${(avatarSrc || d.avatarRef) ? `<button type="button" style="color:var(--text-muted);" data-action="reset-edit-avatar">Reset</button>` : ""}
            </div>

            <div class="field-group">
              <label class="field-label" for="ep-name">Full Name</label>
              <div class="input-wrap"><input id="ep-name" name="fullName" type="text" value="${esc(d.fullName)}" required /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-username">@username</label>
              <div class="input-wrap"><input id="ep-username" name="username" type="text" value="${esc(d.username)}" required /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-email">Email Address</label>
              <div class="input-wrap">${icon("mail", 17, "#1877F2")}<input id="ep-email" name="email" type="email" placeholder="you@example.com" value="${esc(d.email || "")}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-dob">Date of Birth</label>
              <div class="input-wrap">${icon("calendar", 17, "#1877F2")}<input id="ep-dob" name="dateOfBirth" type="date" value="${esc(d.dateOfBirth || "")}" /></div>
            </div>
            <div class="field-group">
              <span class="field-label">Gender</span>
              <input id="ep-gender-input" name="gender" type="hidden" value="${esc(d.gender || "")}" />
              <div class="gender-chips" role="radiogroup" aria-label="Gender">
                ${GENDER_OPTIONS.map((g) => `
                  <button type="button" class="gender-chip ${d.gender === g ? "active" : ""}" data-action="select-ep-gender" data-gender="${g}">${g}</button>
                `).join("")}
              </div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-city">Current City</label>
              <div class="input-wrap">${icon("city", 17, "#1877F2")}<input id="ep-city" name="city" type="text" placeholder="e.g. Dhaka" value="${esc(d.city || "")}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-hometown">Hometown (Optional)</label>
              <div class="input-wrap">${icon("locationPin", 17, "#1877F2")}<input id="ep-hometown" name="hometown" type="text" placeholder="e.g. Chattogram" value="${esc(d.hometown || "")}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-country">Country</label>
              <div class="input-wrap">${icon("globe", 17, "#1877F2")}<input id="ep-country" name="country" type="text" placeholder="e.g. Bangladesh" value="${esc(d.country || "")}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="ep-bio">Bio</label>
              <div class="input-wrap"><textarea id="ep-bio" name="bio" placeholder="Tell Vibness about yourself...">${esc(d.bio)}</textarea></div>
            </div>

            <button type="submit" class="btn-primary-crimson">Save Profile</button>
          </form>
        </div>
      </div>
    `;
  }

  if (ui.modal === "NOTIFICATIONS") {
    const notifs = store.notificationsByUser[activeUser.id] || [];
    const unread = notifs.filter((n) => !n.isRead).length;
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <div>
              <h2>Notifications</h2>
              <div style="font-size:0.76rem;color:var(--crimson-primary);">${unread} unread alerts</div>
            </div>
            <div style="display:flex;align-items:center;gap:6px;">
              ${unread > 0 ? `<button class="btn-link-amber" data-action="mark-all-read">${icon("doneAll", 15, "#0A66C2")} Mark all read</button>` : ""}
              <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
            </div>
          </div>

          ${!notifs.length
            ? `<div style="text-align:center;padding:34px 12px;">
                ${icon("bell", 36, "#1877F2")}
                <h3 style="margin:10px 0 4px;">No activity notifications yet</h3>
                <p style="margin:0;color:var(--text-secondary);font-size:0.88rem;">Likes, comments, promotions, stories, voice notes, and calls will appear here.</p>
              </div>`
            : `<div style="display:flex;flex-direction:column;gap:10px;">
                ${notifs.map((n) => `
                  <button class="summary-card" style="text-align:left;background:${n.isRead ? "#FFFFFF" : "#E7F3FF"};border-color:${n.isRead ? "var(--slate-border)" : "rgba(24,119,242,0.45)"};" data-action="click-notification" data-notif-id="${esc(n.id)}">
                    <div style="display:flex;justify-content:space-between;align-items:center;">
                      <strong style="font-size:0.9rem;">${esc(n.title)}</strong>
                      <span style="font-size:0.72rem;color:var(--text-muted);">${esc(n.timestamp)}</span>
                    </div>
                    <div style="font-size:0.84rem;color:var(--text-secondary);">${esc(n.message)}</div>
                  </button>
                `).join("")}
              </div>`
          }
        </div>
      </div>
    `;
  }

  if (ui.modal === "COMMENTS") {
    const post = store.posts.find((p) => p.id === ui.commentPostId);
    if (!post) return "";
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Comments (${(post.comments || []).length})</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
          </div>
          ${!(post.comments || []).length
            ? `<div style="text-align:center;padding:24px 0;color:var(--text-secondary);">No comments yet. Be the first to comment on this post.</div>`
            : `<div style="display:flex;flex-direction:column;gap:10px;max-height:260px;overflow-y:auto;">
                ${post.comments.map((c) => `
                  <div class="summary-card" style="padding:12px;gap:4px;">
                    <div style="display:flex;align-items:center;gap:6px;">
                      <strong style="font-size:0.88rem;">${esc(c.authorName)}</strong>
                      ${c.isVerified ? verifiedBadgeHtml(14) : ""}
                      <span style="font-size:0.74rem;color:var(--text-muted);">${esc(c.authorHandle)}</span>
                      <span style="margin-left:auto;font-size:0.72rem;color:var(--text-muted);">${esc(c.timestamp)}</span>
                    </div>
                    <div style="font-size:0.88rem;color:var(--text-secondary);">${esc(c.text)}</div>
                  </div>
                `).join("")}
              </div>`
          }
          <form style="display:flex;gap:8px;align-items:center;" data-form="add-comment">
            <div class="input-wrap" style="flex:1;"><input id="comment-draft-input" name="comment" type="text" placeholder="Add a comment..." required /></div>
            <button type="submit" class="btn-primary-crimson" style="min-height:50px;padding:0 16px;">${icon("send", 18, "#FFFFFF")}</button>
          </form>
        </div>
      </div>
    `;
  }

  if (ui.modal === "EDIT_POST" && ui.editPostDraft) {
    const d = ui.editPostDraft;
    const aud = d.audience === "FRIENDS" ? "FRIENDS" : "PUBLIC";
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Edit Post</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal" aria-label="Close edit post">${icon("close", 18, "#65676B")}</button>
          </div>
          <form class="auth-form" data-form="edit-post">
            <div class="field-group">
              <label class="field-label" for="epost-title">Title / Headline (Optional)</label>
              <div class="input-wrap"><input id="epost-title" name="title" type="text" placeholder="Add a title..." value="${esc(d.title || "")}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="epost-caption">Caption</label>
              <div class="input-wrap"><textarea id="epost-caption" name="caption" placeholder="Update your post...">${esc(d.caption || "")}</textarea></div>
            </div>
            <div class="field-group">
              <span class="field-label">Audience</span>
              <div class="audience-chip-row" role="radiogroup" aria-label="Post audience">
                <button type="button" class="audience-chip ${aud === "PUBLIC" ? "active" : ""}" data-action="set-edit-audience" data-audience="PUBLIC">
                  ${icon("globe", 16, "currentColor")} <span>Public</span>
                </button>
                <button type="button" class="audience-chip ${aud === "FRIENDS" ? "active" : ""}" data-action="set-edit-audience" data-audience="FRIENDS">
                  ${icon("group", 16, "currentColor")} <span>Friends</span>
                </button>
              </div>
            </div>
            <div class="field-group">
              <label class="field-label" for="epost-keywords">Keywords (comma-separated)</label>
              <div class="input-wrap"><input id="epost-keywords" name="keywords" type="text" value="${esc(d.keywords || "")}" /></div>
            </div>
            <div class="field-group">
              <label class="field-label" for="epost-hashtags">Hashtags</label>
              <div class="input-wrap">${icon("tag", 17, "#1877F2")}<input id="epost-hashtags" name="hashtags" type="text" value="${esc(d.hashtags || "")}" /></div>
            </div>
            <button type="submit" class="btn-primary-crimson">Save Changes</button>
          </form>
        </div>
      </div>
    `;
  }

  if (ui.modal === "SHARE_POST") {
    const post = store.posts.find((p) => p.id === ui.sharePostId);
    if (!post) return "";
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>Share Post</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal" aria-label="Close share sheet">${icon("close", 18, "#65676B")}</button>
          </div>
          <div class="share-post-preview">
            <div style="display:flex;align-items:center;gap:8px;">
              ${avatarHtml(post.creator?.fullName || "Creator", post.creator?.avatarRef, 30)}
              <strong style="font-size:0.86rem;">${esc(post.creator?.fullName || "Creator")}</strong>
              ${post.creator?.isVerified === true ? verifiedBadgeHtml(13) : ""}
            </div>
            ${post.title ? `<div style="font-weight:700;font-size:0.88rem;">${esc(post.title)}</div>` : ""}
            <div style="font-size:0.82rem;color:#4B4F56;">${esc((post.caption || "Shared post on Vibness").slice(0, 140))}</div>
          </div>
          <div class="share-option-list">
            <button type="button" class="share-option-btn" data-action="share-repost" data-post-id="${esc(post.id)}" data-testid="share-repost-btn">
              <span class="share-option-icon">${icon("repeat", 20, "#1877F2")}</span>
              <div>
                <div style="font-weight:700;font-size:0.92rem;">Share to Vibness Feed</div>
                <div style="font-size:0.78rem;color:#65676B;">Repost this directly to your followers</div>
              </div>
            </button>
            <button type="button" class="share-option-btn" data-action="share-copy-link" data-post-id="${esc(post.id)}" data-testid="share-copy-link-btn">
              <span class="share-option-icon">${icon("link", 20, "#1877F2")}</span>
              <div>
                <div style="font-weight:700;font-size:0.92rem;">Copy Post Link</div>
                <div style="font-size:0.78rem;color:#65676B;">Copy link to clipboard and count share</div>
              </div>
            </button>
            <button type="button" class="share-option-btn" data-action="share-native" data-post-id="${esc(post.id)}" data-testid="share-native-btn">
              <span class="share-option-icon">${icon("share", 20, "#1877F2")}</span>
              <div>
                <div style="font-weight:700;font-size:0.92rem;">Share via Apps</div>
                <div style="font-size:0.78rem;color:#65676B;">Send through WhatsApp, Messenger, SMS, or more</div>
              </div>
            </button>
          </div>
        </div>
      </div>
    `;
  }

  if (ui.modal === "VIDEO_PLAYER") {
    const video = store.posts.find((p) => p.id === ui.videoPlayerPostId);
    if (!video) return "";
    const isLiked = (video.likedByUserIds || []).includes(activeUser.id);
    const videoSrc = resolveMediaSrc(video.mediaRef);
    const recNext = recommendedNextVideos(store.posts, video.id, store.signalsByUser[activeUser.id]).slice(0, 4);

    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet fullscreen" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2 style="color:var(--crimson-primary);">Vibness Player</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#050505")}</button>
          </div>

          <div class="video-thumb-16x9" style="border-radius:16px;background:#0A101D;">
            ${videoSrc
              ? `<video id="modal-video-el" src="${esc(videoSrc)}" controls autoplay playsinline style="width:100%;height:100%;object-fit:contain;"></video>`
              : `<div style="text-align:center;">${icon("play", 44, "#FFFFFF")}<div style="margin-top:8px;color:#E2E8F0;font-size:0.86rem;">${esc(video.title || "Vibness Video")} (${esc(video.durationText || "08:45")})</div></div>`
            }
          </div>

          ${video.promotionInfo ? promotedBadgeHtml(video.promotionInfo) : ""}
          <h3 style="margin:0;font-family:var(--font-display);font-size:1.3rem;">${esc(video.title || "Vibness Video")}</h3>

          <div style="display:flex;align-items:center;gap:10px;">
            ${avatarHtml(video.creator.fullName, video.creator.avatarRef, 42)}
            <div>
              <div style="display:flex;align-items:center;gap:5px;font-weight:700;">
                <span>${esc(video.creator.fullName)}</span>
                ${video.creator.isVerified ? verifiedBadgeHtml(15) : ""}
              </div>
              <div style="font-size:0.76rem;color:var(--text-secondary);">${esc(video.creator.username)} • ${Math.max(1, video.viewsCount || 1)} views • ${esc(video.createdAt)}</div>
            </div>
          </div>

          ${video.caption ? `<div class="summary-card" style="padding:12px;color:var(--text-secondary);font-size:0.88rem;">${esc(video.caption)}</div>` : ""}

          <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;">
            <button class="btn-outline-crimson" style="border-color:var(--slate-border);background:#FFFFFF;color:var(--text-primary);" data-action="toggle-like" data-post-id="${esc(video.id)}">
              ${icon(isLiked ? "heartFilled" : "heart", 18, isLiked ? "#FA383E" : "#4B4F56")}
              <span>${formatCompactCount((video.likedByUserIds || []).length)}</span>
            </button>
            <button class="btn-outline-crimson" style="border-color:var(--slate-border);background:#FFFFFF;color:var(--text-primary);" data-action="open-comments" data-post-id="${esc(video.id)}">
              ${icon("comment", 18, "#4B4F56")}
              <span>${(video.comments || []).length}</span>
            </button>
            <button class="btn-outline-crimson" style="border-color:var(--slate-border);background:#FFFFFF;color:var(--text-primary);" data-action="share-post" data-post-id="${esc(video.id)}">
              ${icon("share", 18, "#4B4F56")}
              <span>Share</span>
            </button>
          </div>

          <button class="btn-primary-crimson" data-action="open-promote" data-post-id="${esc(video.id)}">
            ${icon("bolt", 18, "#FFFFFF")}
            <span>${video.promotionInfo ? "Promoted • View / Re-boost" : "Boost Video"}</span>
          </button>

          ${recNext.length ? `
            <div>
              <h4 style="margin:6px 0 10px;color:var(--crimson-primary);">Recommended Next</h4>
              <div style="display:flex;flex-direction:column;gap:8px;">
                ${recNext.map((rec) => `
                  <button class="chat-thread-card" data-action="open-video-player" data-post-id="${esc(rec.post.id)}">
                    <div style="width:84px;height:52px;border-radius:10px;background:#0E1B33;display:flex;align-items:center;justify-content:center;flex-shrink:0;">
                      ${icon("play", 22, "#FFFFFF")}
                    </div>
                    <div style="flex:1;min-width:0;">
                      <div style="font-weight:700;font-size:0.9rem;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(rec.post.title || rec.post.caption)}</div>
                      <div style="font-size:0.74rem;color:var(--crimson-primary);margin-top:3px;">${esc(rec.reasonLabel)}</div>
                    </div>
                  </button>
                `).join("")}
              </div>
            </div>
          ` : ""}
        </div>
      </div>
    `;
  }

  if (ui.modal === "NEW_CHAT") {
    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <h2>New Message</h2>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
          </div>
          <p style="margin:0;font-size:0.88rem;color:var(--text-secondary);">Enter a creator @username or name to start chatting.</p>
          <form class="auth-form" data-form="new-chat">
            <div class="input-wrap"><input id="new-chat-input" name="recipient" type="text" placeholder="@username" required /></div>
            <button type="button" class="btn-outline-amber" style="width:100%;" data-action="start-chat-direct" data-query="${esc(activeUser.username)}">Message Myself (${esc(activeUser.username)})</button>
            <button type="submit" class="btn-primary-crimson">Start Chat</button>
          </form>
        </div>
      </div>
    `;
  }

  if (ui.modal === "PROMOTE") {
    const draft = ui.promotionDraft;
    if (!draft) return "";
    const reach = estimateReachRange(draft.budgetBdt, draft.durationDays);

    if (draft.submittedInfo) {
      const info = draft.submittedInfo;
      return `
        <div class="modal-backdrop" data-action="close-modal-backdrop">
          <div class="modal-sheet" role="dialog" aria-modal="true">
            <div style="text-align:center;display:flex;flex-direction:column;align-items:center;gap:10px;">
              <div style="width:68px;height:68px;border-radius:50%;background:rgba(66,183,42,0.14);border:1.5px solid var(--emerald-success);display:flex;align-items:center;justify-content:center;">
                ${icon("check", 38, "#42B72A")}
              </div>
              <h2 style="margin:0;color:#2D8A1A;">${esc(info.statusLabel)}</h2>
              <p style="margin:0;color:var(--text-secondary);font-size:0.88rem;">Your Send Money record has been saved to local storage and attached to your post.</p>
            </div>
            <div class="summary-card">
              <div class="summary-row"><span class="k">Method</span><span class="v">${esc(PAYMENT_METHODS[info.paymentMethod]?.displayName)} (Send Money)</span></div>
              <div class="summary-row"><span class="k">Sent To</span><span class="v">${esc(info.receiverNumber)}</span></div>
              <div class="summary-row"><span class="k">Sender Phone</span><span class="v">${esc(info.senderPhoneNumber)}</span></div>
              <div class="summary-row"><span class="k">TrxID</span><span class="v">${esc(info.transactionId)}</span></div>
              <div class="summary-row"><span class="k">Amount</span><span class="v">৳${info.budgetBdt} BDT (${info.durationDays}d)</span></div>
            </div>
            <button class="btn-outline-crimson" style="width:100%;" data-action="close-modal">Done</button>
          </div>
        </div>
      `;
    }

    if (draft.selectedMethod) {
      const m = PAYMENT_METHODS[draft.selectedMethod];
      return `
        <div class="modal-backdrop" data-action="close-modal-backdrop">
          <div class="modal-sheet" role="dialog" aria-modal="true">
            <div style="border-radius:18px;padding:16px;background:linear-gradient(135deg,${m.color},${m.dark});display:flex;align-items:center;justify-content:space-between;">
              <div style="display:flex;align-items:center;gap:10px;">
                <button style="color:#fff;" data-action="promo-back-setup" aria-label="Back">${icon("back", 20, "#FFFFFF")}</button>
                <div>
                  <div style="font-weight:700;font-size:1.1rem;color:#fff;">${esc(m.displayName)} Send Money</div>
                  <div style="font-size:0.75rem;color:rgba(255,255,255,0.88);">Personal Wallet Payment</div>
                </div>
              </div>
              <span style="padding:6px 10px;border-radius:10px;background:rgba(255,255,255,0.22);color:#fff;font-weight:700;font-size:0.86rem;">৳${draft.budgetBdt} BDT</span>
            </div>

            <div class="summary-card" style="border-color:${m.color};">
              <div style="font-weight:700;color:var(--crimson-primary);font-size:0.88rem;">Send Money Instructions</div>
              <div class="summary-row"><span class="k">Payment Type</span><span class="v">Send Money</span></div>
              <div class="summary-row"><span class="k">Payable Amount</span><span class="v">৳${draft.budgetBdt} BDT</span></div>
              <hr style="border:none;border-top:1px solid var(--slate-border);width:100%;margin:4px 0;" />
              <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
                <div>
                  <div style="font-size:0.74rem;color:var(--text-muted);">Personal Number</div>
                  <strong style="font-size:1.25rem;letter-spacing:0.5px;">${VIBNESS_SEND_MONEY_NUMBER}</strong>
                </div>
                <button type="button" class="btn-outline-crimson" style="border-color:${m.color};color:${m.color};background:transparent;" data-action="copy-send-money">
                  ${icon("copy", 15, m.color)} <span>Copy Number</span>
                </button>
              </div>
            </div>

            <form class="auth-form" data-form="submit-promo-payment">
              <div class="field-group">
                <label class="field-label" for="promo-sender">Sender Phone Number</label>
                <div class="input-wrap">${icon("phoneAndroid", 18, m.color)}<input id="promo-sender" name="senderPhone" type="tel" maxlength="13" placeholder="01XXXXXXXXX" required /></div>
              </div>
              <div class="field-group">
                <label class="field-label" for="promo-trx">Transaction ID (TrxID)</label>
                <div class="input-wrap"><input id="promo-trx" name="trxId" type="text" placeholder="e.g. BKH84X92LP" required /></div>
              </div>
              <button type="submit" class="btn-primary-crimson" style="background:${m.color};">Submit Payment</button>
            </form>
          </div>
        </div>
      `;
    }

    return `
      <div class="modal-backdrop" data-action="close-modal-backdrop">
        <div class="modal-sheet" role="dialog" aria-modal="true">
          <div class="modal-header">
            <div style="display:flex;align-items:center;gap:10px;">
              <span style="width:36px;height:36px;border-radius:10px;background:#E7F3FF;display:flex;align-items:center;justify-content:center;">${icon("bolt", 20, "#1877F2")}</span>
              <div>
                <h2>Promote Post</h2>
                <div style="font-size:0.74rem;color:var(--text-muted);">${esc((draft.post.title || draft.post.caption || "Selected Post").slice(0, 42))}</div>
              </div>
            </div>
            <button class="icon-circle-btn" style="width:36px;height:36px;" data-action="close-modal">${icon("close", 18, "#65676B")}</button>
          </div>

          <div class="summary-card">
            <div class="summary-row"><span class="k" style="color:var(--text-primary);font-weight:600;">Campaign Duration</span><span class="v" style="color:var(--crimson-primary);">${draft.durationDays} Days</span></div>
            <input id="promo-duration-slider" class="range-slider" type="range" min="1" max="14" step="1" value="${draft.durationDays}" />
            <div class="summary-row"><span class="k" style="color:var(--text-primary);font-weight:600;">Budget (BDT ৳)</span><span class="v" style="color:var(--amber-secondary);">৳${draft.budgetBdt} BDT</span></div>
            <input id="promo-budget-slider" class="range-slider amber" type="range" min="200" max="5000" step="100" value="${draft.budgetBdt}" />
          </div>

          <div class="summary-card" style="background:#E7F3FF;border-color:rgba(24,119,242,0.35);flex-direction:row;align-items:center;gap:12px;">
            <span style="width:44px;height:44px;border-radius:50%;background:rgba(24,119,242,0.14);display:flex;align-items:center;justify-content:center;flex-shrink:0;">
              ${icon("trending", 22, "#1877F2")}
            </span>
            <div>
              <div style="font-size:0.74rem;color:var(--amber-secondary);font-weight:700;">Estimated Reach</div>
              <strong style="font-size:1.05rem;">${esc(reach)}</strong>
              <div style="font-size:0.74rem;color:var(--text-secondary);">৳${draft.budgetBdt} total • ${draft.durationDays} days</div>
            </div>
          </div>

          <div style="font-size:0.88rem;font-weight:700;color:var(--amber-secondary);">Choose Payment Method (Send Money)</div>
          <div class="wallet-grid">
            ${Object.values(PAYMENT_METHODS).map((m) => `
              <button class="wallet-btn" style="background:${m.color};" data-action="select-promo-wallet" data-method="${m.id}">
                ${icon("wallet", 18, "#FFFFFF")}
                <span>${m.displayName}</span>
              </button>
            `).join("")}
          </div>
        </div>
      </div>
    `;
  }

  return "";
}

export function renderCallOverlay(call) {
  if (!call) return "";
  return `
    <div class="call-overlay" role="dialog" aria-modal="true" aria-label="Active call">
      <video id="call-webcam-video" class="call-webcam ${call.isVideoCall && call.isCameraEnabled ? "" : "hidden"}" autoplay muted playsinline></video>

      <div style="position:relative;z-index:2;padding:7px 14px;border-radius:999px;background:rgba(255,255,255,0.92);border:1px solid ${call.isConnected ? "rgba(66,183,42,0.65)" : "rgba(24,119,242,0.55)"};display:inline-flex;align-items:center;gap:8px;font-size:0.86rem;font-weight:700;color:#050505;">
        <span style="width:9px;height:9px;border-radius:50%;background:${call.isConnected ? "#42B72A" : "#1877F2"};"></span>
        <span>${call.isConnected ? `${call.isVideoCall ? "Video" : "Audio"} Call • ${formatDurationMmSs(call.elapsedSeconds)}` : call.isVideoCall ? "Connecting Video Call..." : "Ringing Audio Call..."}</span>
      </div>

      <div style="position:relative;z-index:2;text-align:center;display:flex;flex-direction:column;align-items:center;gap:10px;">
        ${(!call.isVideoCall || !call.isCameraEnabled || !call.hasCameraStream) ? `
          <div style="padding:6px;border-radius:50%;border:2.5px solid rgba(24,119,242,0.55);background:#FFFFFF;">
            ${avatarHtml(call.participantName, call.participantAvatarRef, 104)}
          </div>
        ` : ""}
        <div style="display:flex;align-items:center;gap:6px;font-family:var(--font-display);font-size:1.5rem;font-weight:700;color:${call.isVideoCall && call.isCameraEnabled && call.hasCameraStream ? "#FFFFFF" : "#050505"};">
          <span>${esc(call.participantName)}</span>
          ${call.participantVerified ? verifiedBadgeHtml(20) : ""}
        </div>
        <div style="color:${call.isVideoCall && call.isCameraEnabled && call.hasCameraStream ? "#DBEAFE" : "var(--crimson-primary)"};font-weight:600;font-size:0.9rem;">${esc(call.participantHandle)}</div>
      </div>

      <div class="call-controls-dock">
        <button class="call-ctrl-btn" data-action="call-toggle-mute">
          <span class="call-ctrl-circle" style="${call.isMuted ? "background:#E7F3FF;border-color:#1877F2;" : ""}">
            ${icon(call.isMuted ? "micOff" : "mic", 22, call.isMuted ? "#1877F2" : "#050505")}
          </span>
          <span>${call.isMuted ? "Unmute" : "Mute"}</span>
        </button>

        <button class="call-ctrl-btn" data-action="call-toggle-speaker">
          <span class="call-ctrl-circle" style="${call.isSpeakerOn ? "background:#E7F3FF;border-color:#1877F2;" : ""}">
            ${icon(call.isSpeakerOn ? "volumeUp" : "volumeOff", 22, call.isSpeakerOn ? "#1877F2" : "#050505")}
          </span>
          <span>Speaker</span>
        </button>

        ${call.isVideoCall ? `
          <button class="call-ctrl-btn" data-action="call-toggle-camera">
            <span class="call-ctrl-circle" style="${call.isCameraEnabled ? "background:#E7F3FF;border-color:#1877F2;" : ""}">
              ${icon(call.isCameraEnabled ? "video" : "videoOff", 22, call.isCameraEnabled ? "#1877F2" : "#050505")}
            </span>
            <span>Camera</span>
          </button>
        ` : ""}

        <button class="call-ctrl-btn" data-action="end-call">
          <span class="call-ctrl-circle end" style="background:#E41E3F;">${icon("callEnd", 25, "#FFFFFF")}</span>
          <span style="color:var(--rose-error);font-weight:700;">End</span>
        </button>
      </div>
    </div>
  `;
}
