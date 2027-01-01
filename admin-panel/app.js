import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import { getAuth, GoogleAuthProvider, signInWithPopup, signOut, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import {
  getFirestore, collection, doc, getDoc, setDoc, updateDoc, deleteDoc,
  addDoc, onSnapshot, serverTimestamp
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";

// Shared Firebase Project & Named Enterprise Database (matches Android app/google-services.json & firebase_applet_config.xml)
const firebaseConfig = {
  apiKey: "REPLACE_WITH_WEB_API_KEY_FROM_FIREBASE_CONSOLE",
  authDomain: "gen-lang-client-0240296578.firebaseapp.com",
  projectId: "gen-lang-client-0240296578",
  storageBucket: "gen-lang-client-0240296578.firebasestorage.app",
  messagingSenderId: "91158884168"
};
const DATABASE_ID = "ai-studio-android-kisanmit-1f0d6f1e-5f67-43c8-8ebb-d611367b27f1";
const BOOTSTRAPPED_SUPER_ADMIN = "funinlife786@gmail.com";

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getFirestore(app, DATABASE_ID);
const provider = new GoogleAuthProvider();

let currentUser = null;
let currentRole = "none";
let cachedGuides = [];
let cachedSuggestions = [];

const $ = (id) => document.getElementById(id);

function showToast(msg) {
  const t = $("toast");
  t.textContent = msg;
  t.classList.remove("hidden");
  setTimeout(() => t.classList.add("hidden"), 3200);
}

function escapeHtml(s = "") {
  return String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;" }[c]));
}

async function resolveAdminRole(user) {
  if (user.email?.toLowerCase() === BOOTSTRAPPED_SUPER_ADMIN && user.emailVerified) {
    return "super_admin";
  }
  try {
    const snap = await getDoc(doc(db, "admin_users", user.uid));
    if (snap.exists() && snap.data().active === true) {
      return snap.data().role || "none";
    }
  } catch (e) {
    console.warn("Admin lookup failed:", e);
  }
  return "none";
}

async function logAudit(action, targetCollection, targetId, summary) {
  if (!currentUser) return;
  try {
    await addDoc(collection(db, "audit_logs"), {
      actorUid: currentUser.uid,
      actorEmail: currentUser.email || "admin@kisanmitra.in",
      action,
      targetCollection,
      targetId,
      summary,
      createdAt: serverTimestamp()
    });
  } catch (_) {}
}

// Navigation switching
document.querySelectorAll(".nav-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".nav-btn").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    document.querySelectorAll(".panel-section").forEach((s) => s.classList.add("hidden"));
    $("sec-" + btn.dataset.section).classList.remove("hidden");
  });
});

$("google-login-btn").addEventListener("click", async () => {
  $("login-error").classList.add("hidden");
  try {
    await signInWithPopup(auth, provider);
  } catch (err) {
    $("login-error").textContent = err.message;
    $("login-error").classList.remove("hidden");
  }
});

$("logout-btn").addEventListener("click", () => signOut(auth));

onAuthStateChanged(auth, async (user) => {
  if (!user) {
    currentUser = null;
    $("login-view").classList.remove("hidden");
    $("admin-app").classList.add("hidden");
    return;
  }
  const role = await resolveAdminRole(user);
  if (role === "none") {
    $("login-error").textContent = "Access denied: Account is not registered as Super Admin or Content Manager.";
    $("login-error").classList.remove("hidden");
    await signOut(auth);
    return;
  }
  currentUser = user;
  currentRole = role;
  $("admin-role-badge").textContent = role.toUpperCase();
  $("admin-email").textContent = user.email || "";
  $("login-view").classList.add("hidden");
  $("admin-app").classList.remove("hidden");
  startRealtimeListeners();
});

function startRealtimeListeners() {
  // Crop Guides
  onSnapshot(collection(db, "crop_guides"), (snap) => {
    cachedGuides = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    $("kpi-guides").textContent = cachedGuides.length;
    $("kpi-published").textContent = cachedGuides.filter((g) => g.published).length;
    renderGuidesTable();
  });

  // Categories
  onSnapshot(collection(db, "crop_categories"), (snap) => {
    const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() })).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
    $("categories-list").innerHTML = `<table><tr><th>ID</th><th>English</th><th>Hindi</th><th>Order</th></tr>${
      rows.map((c) => `<tr><td>${escapeHtml(c.id)}</td><td>${escapeHtml(c.nameEn)}</td><td>${escapeHtml(c.nameHi)}</td><td>${c.sortOrder ?? 0}</td></tr>`).join("")
    }</table>`;
  });

  // Schemes
  onSnapshot(collection(db, "government_schemes"), (snap) => {
    $("kpi-schemes").textContent = snap.size;
    const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    $("schemes-list").innerHTML = `<table><tr><th>Scheme</th><th>State</th><th>Verified</th><th>Link</th></tr>${
      rows.map((s) => `<tr><td>${escapeHtml(s.nameEn)} / ${escapeHtml(s.nameHi)}</td><td>${escapeHtml(s.stateApplicability)}</td><td>${escapeHtml(s.lastVerifiedDate)}</td><td><a href="${escapeHtml(s.officialUrl)}" target="_blank">Portal</a></td></tr>`).join("")
    }</table>`;
  });

  // Mandi Prices
  onSnapshot(collection(db, "mandi_prices"), (snap) => {
    const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    $("mandi-list").innerHTML = `<table><tr><th>Crop</th><th>Mandi</th><th>Min</th><th>Modal</th><th>Max</th><th>Date</th></tr>${
      rows.map((m) => `<tr><td>${escapeHtml(m.cropNameEn)}</td><td>${escapeHtml(m.mandiName)}, ${escapeHtml(m.district)}</td><td>₹${m.minPrice}</td><td><strong>₹${m.modalPrice}</strong></td><td>₹${m.maxPrice}</td><td>${escapeHtml(m.marketDate)}</td></tr>`).join("")
    }</table>`;
  });

  // Notifications
  onSnapshot(collection(db, "notifications"), (snap) => {
    const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    $("notifications-list").innerHTML = `<table><tr><th>Hindi Title</th><th>English Title</th><th>State</th></tr>${
      rows.map((n) => `<tr><td>${escapeHtml(n.titleHi)}</td><td>${escapeHtml(n.titleEn)}</td><td>${escapeHtml(n.targetState)}</td></tr>`).join("")
    }</table>`;
  });

  // Farmers
  onSnapshot(collection(db, "farmer_profiles"), (snap) => {
    $("kpi-farmers").textContent = snap.size;
    const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    $("farmers-list").innerHTML = `<table><tr><th>Name</th><th>Mobile</th><th>Location</th><th>PIN</th><th>Lang</th></tr>${
      rows.map((f) => `<tr><td>${escapeHtml(f.farmerName)}</td><td>${escapeHtml(f.mobileNumber)}</td><td>${escapeHtml(f.village)}, ${escapeHtml(f.district)}, ${escapeHtml(f.state)}</td><td>${escapeHtml(f.pinCode)}</td><td>${escapeHtml(f.preferredLanguage)}</td></tr>`).join("")
    }</table>`;
  });

  // Complaints
  onSnapshot(collection(db, "complaints"), (snap) => {
    const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    $("kpi-complaints").textContent = rows.filter((c) => c.status !== "RESOLVED").length;
    $("complaints-list").innerHTML = `<table><tr><th>Farmer</th><th>Subject</th><th>Message</th><th>Status</th><th>Action</th></tr>${
      rows.map((c) => `<tr><td>${escapeHtml(c.farmerName)}</td><td>${escapeHtml(c.subject)}</td><td>${escapeHtml(c.message)}</td><td>${escapeHtml(c.status)}</td><td>${
        c.status !== "RESOLVED" ? `<button class="btn-primary" onclick="window.resolveComplaint('${escapeHtml(c.id)}')">Resolve</button>` : "Done"
      }</td></tr>`).join("")
    }</table>`;
  });

  // Suggestion Box (Feedback & Feature Requests)
  onSnapshot(collection(db, "suggestions"), (snap) => {
    cachedSuggestions = snap.docs
      .map((d) => ({ id: d.id, ...d.data() }))
      .sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
    $("kpi-suggestions").textContent = cachedSuggestions.filter((s) => s.status === "NEW").length;
    renderSuggestionsTable();
  });

  // Audit logs
  onSnapshot(collection(db, "audit_logs"), (snap) => {
    const rows = snap.docs.map((d) => d.data()).slice(0, 12);
    $("audit-list").innerHTML = rows.map((r) => `<li><strong>${escapeHtml(r.action)}</strong> on ${escapeHtml(r.targetCollection)} — ${escapeHtml(r.summary)} (${escapeHtml(r.actorEmail)})</li>`).join("");
  });
}

function renderGuidesTable() {
  $("guides-table-wrap").innerHTML = `<table><tr><th>Crop</th><th>Category</th><th>Status</th><th>Actions</th></tr>${
    cachedGuides.map((g) => `<tr>
      <td><strong>${escapeHtml(g.cropNameHi)}</strong> (${escapeHtml(g.cropNameEn)})</td>
      <td>${escapeHtml(g.categoryId)}</td>
      <td><span class="${g.published ? "badge-pub" : "badge-draft"}">${g.published ? "PUBLISHED" : "DRAFT"}</span></td>
      <td>
        <button class="btn-outline" onclick="window.editGuide('${escapeHtml(g.id)}')">Edit</button>
        <button class="btn-primary" onclick="window.toggleGuide('${escapeHtml(g.id)}', ${!g.published})">${g.published ? "Unpublish" : "Publish"}</button>
        <button class="btn-danger" onclick="window.deleteGuide('${escapeHtml(g.id)}')">Delete</button>
      </td>
    </tr>`).join("")
  }</table>`;
}

function renderSuggestionsTable() {
  const filterVal = $("suggestions-status-filter")?.value || "ALL";
  const rows = filterVal === "ALL"
    ? cachedSuggestions
    : cachedSuggestions.filter((s) => s.status === filterVal);
  if (rows.length === 0) {
    $("suggestions-list").innerHTML = `<p class="muted">No farmer suggestions match this filter yet.</p>`;
    return;
  }
  const statuses = [
    { key: "NEW", label: "New" },
    { key: "UNDER_REVIEW", label: "Under Review" },
    { key: "PLANNED", label: "Planned" },
    { key: "IMPLEMENTED", label: "Implemented" },
    { key: "DECLINED", label: "Declined" }
  ];
  $("suggestions-list").innerHTML = `<table><tr><th>Farmer</th><th>Category</th><th>Suggestion</th><th>Status (1-Click)</th><th>Admin Notes / Reply</th><th>Actions</th></tr>${
    rows.map((s) => {
      const safeId = escapeHtml(s.id);
      return `<tr>
        <td><strong>${escapeHtml(s.farmerName)}</strong><br/><small class="muted">${escapeHtml(s.farmerLocation || "")}</small></td>
        <td>${escapeHtml(s.category)}</td>
        <td><strong>${escapeHtml(s.title)}</strong><br/><small>${escapeHtml(s.description)}</small></td>
        <td>
          <div class="status-pills" role="group" aria-label="Update suggestion status">
            ${statuses.map((st) => {
              const activeCls = s.status === st.key ? `active status-${st.key.toLowerCase()}` : "";
              return `<button type="button" class="status-pill ${activeCls}" onclick="window.setSuggestionStatus('${safeId}', '${st.key}')">${st.label}</button>`;
            }).join("")}
          </div>
        </td>
        <td>
          <div class="note-editor">
            <textarea id="sug-reply-${safeId}" rows="2" maxlength="1000" placeholder="Add admin note or reply to farmer...">${escapeHtml(s.adminResponse || "")}</textarea>
            <button type="button" class="btn-primary btn-sm" onclick="window.saveSuggestionNote('${safeId}')">Save Note</button>
          </div>
        </td>
        <td>
          <button type="button" class="btn-danger" onclick="window.deleteSuggestion('${safeId}')">Delete</button>
        </td>
      </tr>`;
    }).join("")
  }</table>`;
}

$("suggestions-status-filter")?.addEventListener("change", renderSuggestionsTable);

// Crop Guide CRUD Handlers
$("new-guide-btn").addEventListener("click", () => {
  $("guide-form").reset();
  $("guide-id").value = "";
  $("guide-form-title").textContent = "Create Crop Article";
  $("guide-form").classList.remove("hidden");
});

$("cancel-guide-btn").addEventListener("click", () => $("guide-form").classList.add("hidden"));

window.editGuide = (id) => {
  const g = cachedGuides.find((x) => x.id === id);
  if (!g) return;
  $("guide-id").value = g.id;
  $("guide-category").value = g.categoryId || "cereals";
  $("g-name-en").value = g.cropNameEn || "";
  $("g-name-hi").value = g.cropNameHi || "";
  $("g-image-url").value = g.imageUrl || "";
  $("g-intro-en").value = g.introductionEn || "";
  $("g-intro-hi").value = g.introductionHi || "";
  $("g-climate-en").value = g.climateEn || "";
  $("g-climate-hi").value = g.climateHi || "";
  $("g-soil-en").value = g.soilEn || "";
  $("g-soil-hi").value = g.soilHi || "";
  $("g-sowing-en").value = g.sowingSeasonEn || "";
  $("g-sowing-hi").value = g.sowingSeasonHi || "";
  $("g-seed-en").value = g.seedRequirementEn || "";
  $("g-seed-hi").value = g.seedRequirementHi || "";
  $("g-cult-en").value = g.cultivationEn || "";
  $("g-cult-hi").value = g.cultivationHi || "";
  $("g-fert-en").value = g.fertilizerEn || "";
  $("g-fert-hi").value = g.fertilizerHi || "";
  $("g-irr-en").value = g.irrigationEn || "";
  $("g-irr-hi").value = g.irrigationHi || "";
  $("g-pest-en").value = g.pestDiseaseEn || "";
  $("g-pest-hi").value = g.pestDiseaseHi || "";
  $("g-harvest-en").value = g.harvestingEn || "";
  $("g-harvest-hi").value = g.harvestingHi || "";
  $("g-storage-en").value = g.storageEn || "";
  $("g-storage-hi").value = g.storageHi || "";
  $("g-exp-en").value = g.estimatedExpenseEn || "";
  $("g-exp-hi").value = g.estimatedExpenseHi || "";
  $("g-published").checked = !!g.published;
  $("guide-form-title").textContent = "Edit Crop Article";
  $("guide-form").classList.remove("hidden");
};

window.toggleGuide = async (id, published) => {
  await updateDoc(doc(db, "crop_guides", id), { published, updatedAt: serverTimestamp() });
  await logAudit(published ? "PUBLISH_GUIDE" : "UNPUBLISH_GUIDE", "crop_guides", id, `published=${published}`);
  showToast(published ? "Article published live to Android app!" : "Article moved to Draft");
};

window.deleteGuide = async (id) => {
  if (!confirm("Delete this crop article?")) return;
  await deleteDoc(doc(db, "crop_guides", id));
  await logAudit("DELETE_GUIDE", "crop_guides", id, "Deleted guide");
  showToast("Crop article deleted");
};

window.resolveComplaint = async (id) => {
  await updateDoc(doc(db, "complaints", id), {
    status: "RESOLVED",
    adminNote: "Resolved via Kisan Mitra Admin Web Panel",
    updatedAt: serverTimestamp()
  });
  showToast("Complaint marked resolved");
};

window.setSuggestionStatus = async (id, status) => {
  const existing = cachedSuggestions.find((x) => x.id === id);
  if (existing && existing.status === status) return;
  const replyEl = document.getElementById(`sug-reply-${id}`);
  const reply = replyEl ? replyEl.value.trim().slice(0, 1000) : (existing?.adminResponse || "");
  await updateDoc(doc(db, "suggestions", id), {
    status,
    adminResponse: reply || null,
    updatedAt: serverTimestamp()
  });
  await logAudit("UPDATE_SUGGESTION_STATUS", "suggestions", id, `status=${status}`);
  showToast(`Status updated to ${status.replace("_", " ")}`);
};

window.saveSuggestionNote = async (id) => {
  const existing = cachedSuggestions.find((x) => x.id === id);
  const status = existing?.status || "NEW";
  const replyEl = document.getElementById(`sug-reply-${id}`);
  const reply = replyEl ? replyEl.value.trim().slice(0, 1000) : "";
  await updateDoc(doc(db, "suggestions", id), {
    status,
    adminResponse: reply || null,
    updatedAt: serverTimestamp()
  });
  await logAudit("UPDATE_SUGGESTION_NOTE", "suggestions", id, `status=${status}, noteLength=${reply.length}`);
  showToast("Admin note saved & synced!");
};

window.deleteSuggestion = async (id) => {
  if (!confirm("Delete this farmer suggestion?")) return;
  await deleteDoc(doc(db, "suggestions", id));
  await logAudit("DELETE_SUGGESTION", "suggestions", id, "Deleted suggestion");
  showToast("Suggestion deleted");
};

$("guide-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const existingId = $("guide-id").value;
  const payload = {
    categoryId: $("guide-category").value,
    cropNameEn: $("g-name-en").value.trim(),
    cropNameHi: $("g-name-hi").value.trim(),
    introductionEn: $("g-intro-en").value.trim(),
    introductionHi: $("g-intro-hi").value.trim(),
    climateEn: $("g-climate-en").value.trim(),
    climateHi: $("g-climate-hi").value.trim(),
    soilEn: $("g-soil-en").value.trim(),
    soilHi: $("g-soil-hi").value.trim(),
    sowingSeasonEn: $("g-sowing-en").value.trim(),
    sowingSeasonHi: $("g-sowing-hi").value.trim(),
    seedRequirementEn: $("g-seed-en").value.trim(),
    seedRequirementHi: $("g-seed-hi").value.trim(),
    cultivationEn: $("g-cult-en").value.trim(),
    cultivationHi: $("g-cult-hi").value.trim(),
    fertilizerEn: $("g-fert-en").value.trim(),
    fertilizerHi: $("g-fert-hi").value.trim(),
    irrigationEn: $("g-irr-en").value.trim(),
    irrigationHi: $("g-irr-hi").value.trim(),
    pestDiseaseEn: $("g-pest-en").value.trim(),
    pestDiseaseHi: $("g-pest-hi").value.trim(),
    harvestingEn: $("g-harvest-en").value.trim(),
    harvestingHi: $("g-harvest-hi").value.trim(),
    storageEn: $("g-storage-en").value.trim(),
    storageHi: $("g-storage-hi").value.trim(),
    estimatedExpenseEn: $("g-exp-en").value.trim(),
    estimatedExpenseHi: $("g-exp-hi").value.trim(),
    published: $("g-published").checked,
    updatedAt: serverTimestamp()
  };
  const imgUrl = $("g-image-url").value.trim();
  if (imgUrl) payload.imageUrl = imgUrl;

  if (existingId) {
    await updateDoc(doc(db, "crop_guides", existingId), payload);
    await logAudit("UPDATE_GUIDE", "crop_guides", existingId, payload.cropNameEn);
  } else {
    payload.authorId = currentUser.uid;
    payload.createdAt = serverTimestamp();
    const ref = await addDoc(collection(db, "crop_guides"), payload);
    await logAudit("CREATE_GUIDE", "crop_guides", ref.id, payload.cropNameEn);
  }
  $("guide-form").classList.add("hidden");
  showToast("Crop article synced live!");
});

$("cat-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const id = $("cat-id").value.trim().toLowerCase().replace(/[^a-z0-9_-]/g, "_");
  await setDoc(doc(db, "crop_categories", id), {
    nameEn: $("cat-en").value.trim(),
    nameHi: $("cat-hi").value.trim(),
    iconKey: "eco",
    sortOrder: parseInt($("cat-order").value, 10) || 10,
    active: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  showToast("Category saved");
  e.target.reset();
});

$("scheme-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const ref = await addDoc(collection(db, "government_schemes"), {
    nameEn: $("s-name-en").value.trim(),
    nameHi: $("s-name-hi").value.trim(),
    descriptionEn: $("s-desc-en").value.trim(),
    descriptionHi: $("s-desc-hi").value.trim(),
    eligibilityEn: $("s-elig-en").value.trim(),
    eligibilityHi: $("s-elig-en").value.trim(),
    benefitsEn: $("s-ben-en").value.trim(),
    benefitsHi: $("s-ben-en").value.trim(),
    documentsEn: $("s-doc-en").value.trim(),
    documentsHi: $("s-doc-en").value.trim(),
    applicationProcessEn: $("s-proc-en").value.trim(),
    applicationProcessHi: $("s-proc-en").value.trim(),
    officialUrl: $("s-url").value.trim(),
    stateApplicability: $("s-state").value.trim(),
    lastVerifiedDate: new Date().toISOString().slice(0, 10),
    active: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  await logAudit("CREATE_SCHEME", "government_schemes", ref.id, $("s-name-en").value.trim());
  showToast("Government scheme published!");
  e.target.reset();
});

$("mandi-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  await addDoc(collection(db, "mandi_prices"), {
    state: $("m-state").value.trim(),
    district: $("m-district").value.trim(),
    mandiName: $("m-mandi").value.trim(),
    cropNameEn: $("m-crop-en").value.trim(),
    cropNameHi: $("m-crop-hi").value.trim(),
    minPrice: Number($("m-min").value),
    modalPrice: Number($("m-modal").value),
    maxPrice: Number($("m-max").value),
    arrivalQtyQtl: Number($("m-arrival").value),
    marketDate: $("m-date").value.trim(),
    dataSource: "Admin Managed Reference (Agmarknet Ready)",
    demoData: true,
    active: true,
    updatedAt: serverTimestamp()
  });
  showToast("Mandi price added!");
  e.target.reset();
});

$("notif-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  await addDoc(collection(db, "notifications"), {
    titleHi: $("n-title-hi").value.trim(),
    titleEn: $("n-title-en").value.trim(),
    bodyHi: $("n-body-hi").value.trim(),
    bodyEn: $("n-body-en").value.trim(),
    category: "ADVISORY",
    targetState: "All India",
    active: true,
    createdAt: serverTimestamp()
  });
  showToast("Notification broadcast live!");
  e.target.reset();
});

$("role-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  if (currentRole !== "super_admin") {
    showToast("Only Super Admin can assign admin roles.");
    return;
  }
  const uid = $("r-uid").value.trim();
  await setDoc(doc(db, "admin_users", uid), {
    email: $("r-email").value.trim(),
    displayName: $("r-name").value.trim(),
    role: $("r-role").value,
    active: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  showToast("Admin role assigned!");
  e.target.reset();
});
