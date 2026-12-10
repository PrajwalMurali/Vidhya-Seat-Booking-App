import * as THREE from "three";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";

const STORAGE_KEY = "vidhya_frontend_state_v3";
const HOLD_DURATION_SEC = 20 * 60;

const DEFAULT_CENTERS = [
  {
    id: "sms-1",
    name: "SMS Study Centre",
    badge: "3D Room Available",
    theme: "",
    address:
      "2nd Block, 1st Phase, Chandra Layout, 39/1, 3rd Main, Basaveshawara HBCS Layout 2nd Stage, Chandra Layout, Vijayanagar, Bengaluru, Karnataka 560040",
    distanceKm: 0.0,
    totalSeats: 0,
    monthlyReserved: 0,
    availableFlex: 0,
    dayPrice: 0,
    weeklyPrice: 0,
    monthlyPrice: 0,
    updatedMinutesAgo: 0,
    rating: 0,
    wifiMbps: 0,
    acHours: "Not set",
    amenities: [],
    peakHours: [0, 0, 0, 0, 0, 0, 0, 0],
    reviews: []
  }
];

const DEFAULT_MEMBERS = [];

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (_) {}
  return {
    centers: structuredClone(DEFAULT_CENTERS),
    members: structuredClone(DEFAULT_MEMBERS),
    activeHold: null,
    strikes: 0,
    search: "",
    budget: "all",
    filter: "all",
    sort: "seats",
    selectedOwnerCenterId: "sms-1"
  };
}

let state = loadState();

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (_) {}
}

const els = {
  roleTabs: document.querySelectorAll(".role-tab"),
  brandHome: document.getElementById("brand-home"),
  views: {
    explore: document.getElementById("view-explore"),
    pass: document.getElementById("view-pass"),
    owner: document.getElementById("view-owner")
  },
  statCenters: document.getElementById("stat-total-centers"),
  statFlex: document.getElementById("stat-total-flex"),
  statVerified: document.getElementById("stat-verified-centers"),
  resultsCount: document.getElementById("results-count"),
  navHoldBadge: document.getElementById("nav-hold-badge"),
  heroSearchForm: document.getElementById("hero-search-form"),
  searchInput: document.getElementById("search-input"),
  budgetSelect: document.getElementById("budget-select"),
  sortSelect: document.getElementById("sort-select"),
  filterChips: document.querySelectorAll("#amenity-filters .chip"),
  centersGrid: document.getElementById("centers-grid"),
  emptyState: document.getElementById("empty-state"),
  resetFiltersBtn: document.getElementById("reset-filters-btn"),
  strikePill: document.getElementById("strike-pill"),
  activeHoldContainer: document.getElementById("active-hold-container"),
  ownerCenterSelect: document.getElementById("owner-center-select"),
  ownerLastUpdated: document.getElementById("owner-last-updated"),
  ownerTotalSeats: document.getElementById("owner-total-seats"),
  ownerMonthlySeats: document.getElementById("owner-monthly-seats"),
  ownerFlexSeats: document.getElementById("owner-flex-seats"),
  ownerOccupancyBar: document.getElementById("owner-occupancy-bar"),
  btnSeatMinus: document.getElementById("btn-seat-minus"),
  btnSeatPlus: document.getElementById("btn-seat-plus"),
  directFlexInput: document.getElementById("direct-flex-input"),
  btnDirectSet: document.getElementById("btn-direct-set"),
  btnMarkVerified: document.getElementById("btn-mark-verified"),
  ownerSetupForm: document.getElementById("owner-setup-form"),
  setupTotalSeats: document.getElementById("setup-total-seats"),
  setupMonthlySeats: document.getElementById("setup-monthly-seats"),
  setupDayPrice: document.getElementById("setup-day-price"),
  setupWeeklyPrice: document.getElementById("setup-weekly-price"),
  setupMonthlyPrice: document.getElementById("setup-monthly-price"),
  addMemberForm: document.getElementById("add-member-form"),
  memberName: document.getElementById("member-name"),
  memberCabin: document.getElementById("member-cabin"),
  memberStatus: document.getElementById("member-status"),
  ownerMembersTbody: document.getElementById("owner-members-tbody"),
  centerModal: document.getElementById("center-modal"),
  closeModalBtn: document.getElementById("close-modal-btn"),
  modalBody: document.getElementById("modal-body"),
  room3dModal: document.getElementById("room-3d-modal"),
  close3dModalBtn: document.getElementById("close-3d-modal-btn"),
  room3dTitle: document.getElementById("room-3d-title"),
  threeRoomContainer: document.getElementById("three-room-container"),
  toastContainer: document.getElementById("toast-container")
};

function showToast(message) {
  const toast = document.createElement("div");
  toast.className = "toast";
  toast.textContent = message;
  els.toastContainer.appendChild(toast);
  setTimeout(() => toast.remove(), 3200);
}

function getSeatStatusClass(center) {
  const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
  if (maxFlex === 0 || center.availableFlex === 0) return "status-red";
  const ratio = center.availableFlex / maxFlex;
  if (ratio <= 0.25) return "status-amber";
  return "status-green";
}

function formatFreshness(mins) {
  if (mins <= 1) return "Verified just now";
  if (mins < 60) return `Verified ${mins}m ago`;
  return `Updated ${Math.floor(mins / 60)}h ago`;
}

function renderHeroStats() {
  const totalFlex = state.centers.reduce((sum, c) => sum + c.availableFlex, 0);
  const verifiedCount = state.centers.filter((c) => c.updatedMinutesAgo <= 15).length;

  els.statCenters.textContent = state.centers.length;
  els.statFlex.textContent = totalFlex;
  els.statVerified.textContent = verifiedCount;
  els.navHoldBadge.classList.toggle("hidden", !state.activeHold);
}

function getFilteredCenters() {
  const q = state.search.trim().toLowerCase();
  const list = state.centers.filter((c) => {
    const matchesText =
      !q ||
      c.name.toLowerCase().includes(q) ||
      c.address.toLowerCase().includes(q);
    if (!matchesText) return false;

    if (state.budget === "day-low" && c.dayPrice > 100) return false;
    if (state.budget === "monthly-low" && c.monthlyPrice > 2200) return false;

    if (state.filter === "all") return true;
    if (state.filter === "fresh") return c.updatedMinutesAgo <= 15;
    return c.amenities.includes(state.filter);
  });

  list.sort((a, b) => {
    if (state.sort === "seats") return b.availableFlex - a.availableFlex;
    if (state.sort === "distance") return a.distanceKm - b.distanceKm;
    if (state.sort === "freshness") return a.updatedMinutesAgo - b.updatedMinutesAgo;
    if (state.sort === "rating") return b.rating - a.rating;
    return 0;
  });

  return list;
}

function renderExplore() {
  const centers = getFilteredCenters();
  els.centersGrid.innerHTML = "";
  els.resultsCount.textContent = `Showing ${centers.length} center${centers.length === 1 ? "" : "s"}`;

  if (centers.length === 0) {
    els.emptyState.classList.remove("hidden");
    return;
  }
  els.emptyState.classList.add("hidden");

  centers.forEach((center) => {
    const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
    const statusClass = getSeatStatusClass(center);
    const isStale = center.updatedMinutesAgo > 15;
    const isHeldHere = state.activeHold && state.activeHold.centerId === center.id;

    const card = document.createElement("article");
    card.className = "center-card";
    card.innerHTML = `
      <div class="card-banner ${center.theme}">
        <span class="featured-tag">${center.badge}</span>
        <span class="status-pill ${statusClass}">
          ${maxFlex === 0 ? "NOT CONFIGURED" : center.availableFlex === 0 ? "FULL" : `${center.availableFlex} / ${maxFlex} flex free`}
        </span>
      </div>

      <div class="card-body">
        <div>
          <h3 class="card-title">${center.name}</h3>
          <p class="card-address">${center.address}</p>
        </div>

        <div class="pricing-strip">
          <div class="price-tier">
            <span>Day Pass</span>
            <strong>${center.dayPrice > 0 ? `&#8377;${center.dayPrice}` : "Not set"}</strong>
          </div>
          <div class="price-tier">
            <span>Weekly</span>
            <strong>${center.weeklyPrice > 0 ? `&#8377;${center.weeklyPrice}` : "Not set"}</strong>
          </div>
          <div class="price-tier">
            <span>Monthly Cabin</span>
            <strong>${center.monthlyPrice > 0 ? `&#8377;${center.monthlyPrice.toLocaleString("en-IN")}` : "Not set"}</strong>
          </div>
        </div>

        <div class="card-meta-row">
          <span>${center.rating > 0 ? `&#9733; ${center.rating.toFixed(1)}` : "No reviews yet"}</span>
          <span class="freshness-badge ${isStale ? "is-stale" : ""}">
            ${formatFreshness(center.updatedMinutesAgo)}
          </span>
        </div>

        <div class="amenity-tags">
          ${
            center.amenities.length
              ? center.amenities.map((a) => `<span class="amenity-tag">${a}</span>`).join("")
              : `<span class="amenity-tag">Configure details in Owner Register</span>`
          }
        </div>

        <div class="card-actions">
          <button type="button" class="btn btn-secondary" data-action="3d" data-id="${center.id}">
            3D Room View
          </button>
          <button type="button" class="btn btn-secondary" data-action="details" data-id="${center.id}">
            Details
          </button>
          <button
            type="button"
            class="btn ${isHeldHere ? "btn-teal" : "btn-cta"}"
            data-action="hold"
            data-id="${center.id}"
            ${center.availableFlex === 0 && !isHeldHere ? "disabled" : ""}
          >
            ${isHeldHere ? "View Hold" : center.availableFlex === 0 ? "No Flex Seats" : "Hold 20m"}
          </button>
        </div>
      </div>
    `;
    els.centersGrid.appendChild(card);
  });
}

/* ---------------- 3D ROOM VIEW (Three.js) ---------------- */
let threeCtx = null;

function open3DRoomModal(centerId) {
  const center = state.centers.find((c) => c.id === centerId);
  if (!center) return;

  els.room3dTitle.textContent = `${center.name} — 3D Room View`;
  els.room3dModal.classList.remove("hidden");
  initThreeRoom();
}

function close3DRoomModal() {
  els.room3dModal.classList.add("hidden");
  if (threeCtx) {
    cancelAnimationFrame(threeCtx.rafId);
    window.removeEventListener("resize", threeCtx.onResize);
    threeCtx.controls.dispose();
    threeCtx.renderer.dispose();
    els.threeRoomContainer.innerHTML = "";
    threeCtx = null;
  }
}

function initThreeRoom() {
  if (threeCtx) {
    close3DRoomModal();
    els.room3dModal.classList.remove("hidden");
  }

  const container = els.threeRoomContainer;
  container.innerHTML = "";
  const width = container.clientWidth || 800;
  const height = container.clientHeight || 460;

  // 1. Scene & Camera
  const scene = new THREE.Scene();
  scene.background = new THREE.Color(0x1a1a2e);

  const camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 100);
  camera.position.set(6, 5, 6);

  const renderer = new THREE.WebGLRenderer({ antialias: true });
  renderer.setSize(width, height);
  renderer.shadowMap.enabled = true;
  container.appendChild(renderer.domElement);

  const controls = new OrbitControls(camera, renderer.domElement);
  controls.enableDamping = true;
  controls.target.set(0, 1, 0);

  // 2. Lights
  scene.add(new THREE.AmbientLight(0xffffff, 0.6));
  const dirLight = new THREE.DirectionalLight(0xfff5e4, 1.4);
  dirLight.position.set(5, 8, 5);
  dirLight.castShadow = true;
  scene.add(dirLight);

  function makeBox(w, h, d, color, x, y, z) {
    const geo = new THREE.BoxGeometry(w, h, d);
    const mat = new THREE.MeshStandardMaterial({ color });
    const mesh = new THREE.Mesh(geo, mat);
    mesh.position.set(x, y, z);
    mesh.castShadow = true;
    mesh.receiveShadow = true;
    scene.add(mesh);
    return mesh;
  }

  // 3. Room Geometry
  makeBox(5, 0.2, 5, 0xd8c3a5, 0, -0.1, 0);      // Floor
  makeBox(5, 2.8, 0.2, 0xeae7dc, 0, 1.4, -2.4);  // Back Wall
  makeBox(0.2, 2.8, 5, 0xe8e4d8, -2.4, 1.4, 0);  // Left Wall

  // 4. Furniture
  makeBox(2.2, 0.35, 1.1, 0x4a6fa5, -1.0, 0.175, -1.6); // Sofa base
  makeBox(2.2, 0.65, 0.25, 0x3b5984, -1.0, 0.65, -2.05); // Sofa backrest
  makeBox(1.1, 0.08, 0.7, 0x8d5b4c, -0.9, 0.42, -0.2);   // Coffee table top
  makeBox(0.9, 0.38, 0.5, 0x5c3a21, -0.9, 0.19, -0.2);   // Table base
  makeBox(1.6, 0.02, 1.2, 0xc8553d, -0.9, 0.01, -0.2);   // Rug
  makeBox(0.6, 1.8, 0.5, 0x7f5539, 1.7, 0.9, -2.0);      // Bookshelf
  makeBox(1.2, 1.0, 0.25, 0x8ecae6, 0.6, 1.6, -2.38);    // Window frame

  const onResize = () => {
    const w = container.clientWidth || 800;
    const h = container.clientHeight || 460;
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
    renderer.setSize(w, h);
  };
  window.addEventListener("resize", onResize);

  const ctx = { renderer, controls, onResize, rafId: 0 };
  function animate() {
    ctx.rafId = requestAnimationFrame(animate);
    controls.update();
    renderer.render(scene, camera);
  }
  threeCtx = ctx;
  animate();
}

/* ---------------- CENTER DETAILS MODAL ---------------- */
function openCenterModal(centerId) {
  const center = state.centers.find((c) => c.id === centerId);
  if (!center) return;

  const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
  const reviewsHtml = center.reviews.length
    ? center.reviews
        .map(
          (r) => `
            <div style="padding:10px 0; border-bottom:1px solid var(--border);">
              <strong>${r.user}</strong> &bull; <span style="color:var(--amber)">&#9733; ${r.rating}.0</span>
              <p style="margin:4px 0 0; font-size:0.86rem; color:var(--text-muted);">${r.text}</p>
            </div>
          `
        )
        .join("")
    : `<p style="font-size:0.86rem; color:var(--text-muted);">No verified student reviews yet.</p>`;

  els.modalBody.innerHTML = `
    <h2 id="modal-center-name" style="margin:0 0 4px; color:var(--navy);">${center.name}</h2>
    <p style="margin:0 0 14px; font-size:0.88rem; color:var(--text-muted);">${center.address}</p>

    <div class="inventory-breakdown">
      <div class="inv-box"><span>Total Seats</span><strong>${center.totalSeats}</strong></div>
      <div class="inv-box"><span>Monthly Cabins</span><strong>${center.monthlyReserved}</strong></div>
      <div class="inv-box highlight"><span>Available Flex</span><strong>${center.availableFlex} / ${maxFlex}</strong></div>
    </div>

    <h4 style="margin:14px 0 6px; color:var(--navy);">Verified Visitor Reviews</h4>
    <div>${reviewsHtml}</div>

    <div style="margin-top:18px; display:flex; gap:10px; flex-wrap:wrap;">
      <button type="button" class="btn btn-secondary" id="modal-3d-btn">Open 3D Room View</button>
      <button type="button" class="btn btn-cta" id="modal-hold-btn" ${center.availableFlex === 0 ? "disabled" : ""}>
        ${center.availableFlex === 0 ? "No Flex Seats Available" : "Hold Flex Seat for 20 Mins"}
      </button>
    </div>
  `;

  document.getElementById("modal-3d-btn").addEventListener("click", () => {
    closeCenterModal();
    open3DRoomModal(center.id);
  });

  document.getElementById("modal-hold-btn").addEventListener("click", () => {
    closeCenterModal();
    createSeatHold(center.id);
  });

  els.centerModal.classList.remove("hidden");
}

function closeCenterModal() {
  els.centerModal.classList.add("hidden");
}

/* ---------------- HOLDS & CHECK-IN ---------------- */
function createSeatHold(centerId) {
  if (state.strikes >= 3) {
    showToast("Hold paused: 3 missed holds reached. Cooldown active.");
    switchView("pass");
    return;
  }
  if (state.activeHold) {
    showToast("You already have an active hold. Check in or cancel it first.");
    switchView("pass");
    return;
  }

  const center = state.centers.find((c) => c.id === centerId);
  if (!center || center.availableFlex <= 0) {
    showToast("No flex seats available at this center right now.");
    return;
  }

  center.availableFlex -= 1;
  center.updatedMinutesAgo = 0;
  state.activeHold = {
    centerId: center.id,
    centerName: center.name,
    status: "held",
    expiresAt: Date.now() + HOLD_DURATION_SEC * 1000
  };

  saveState();
  renderAll();
  switchView("pass");
  showToast(`Seat held at ${center.name} for 20 minutes!`);
}

function renderPassView() {
  els.strikePill.textContent = `${state.strikes} / 3 Strikes`;
  els.strikePill.className = `status-pill ${state.strikes >= 2 ? "status-red" : "status-green"}`;

  if (!state.activeHold) {
    els.activeHoldContainer.innerHTML = `
      <h3 style="margin:0 0 6px; color:var(--navy);">No Active Seat Hold</h3>
      <p style="margin:0 0 14px; font-size:0.88rem; color:var(--text-muted);">
        Configure seats in Owner Register or hold a flex seat from Explore Centers.
      </p>
      <button type="button" class="btn btn-cta" id="go-explore-btn">Explore Live Seats</button>
    `;
    document.getElementById("go-explore-btn").addEventListener("click", () => switchView("explore"));
    return;
  }

  if (state.activeHold.status === "checked_in") {
    els.activeHoldContainer.innerHTML = `
      <span class="status-pill status-green">CHECKED IN</span>
      <h3 style="margin:10px 0 4px; color:var(--navy);">${state.activeHold.centerName}</h3>
      <p style="margin:0 0 14px; font-size:0.88rem; color:var(--text-muted);">
        QR verified! Your seat is active. Remember to check out when you leave.
      </p>
      <button type="button" class="btn btn-danger" id="btn-checkout-now">Check Out &amp; Free Seat</button>
    `;
    document.getElementById("btn-checkout-now").addEventListener("click", checkoutActiveSession);
    return;
  }

  const remainingMs = Math.max(0, state.activeHold.expiresAt - Date.now());
  const mins = Math.floor(remainingMs / 60000);
  const secs = Math.floor((remainingMs % 60000) / 1000);

  els.activeHoldContainer.innerHTML = `
    <span class="status-pill status-amber">HOLD ACTIVE</span>
    <h3 style="margin:10px 0 2px; color:var(--navy);">${state.activeHold.centerName}</h3>
    <div id="hold-countdown" class="hold-timer">${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}</div>
    <p style="margin:0 0 14px; font-size:0.85rem; color:var(--text-muted);">
      Scan the center's entrance QR before the timer hits 00:00.
    </p>
    <div style="display:flex; gap:10px; flex-wrap:wrap;">
      <button type="button" class="btn btn-teal" id="btn-qr-checkin">Simulate QR Check-In</button>
      <button type="button" class="btn btn-danger" id="btn-cancel-hold">Cancel Hold</button>
    </div>
  `;

  document.getElementById("btn-qr-checkin").addEventListener("click", checkInActiveHold);
  document.getElementById("btn-cancel-hold").addEventListener("click", cancelActiveHold);
}

function checkInActiveHold() {
  if (!state.activeHold) return;
  state.activeHold.status = "checked_in";
  saveState();
  renderAll();
  showToast("QR Check-In verified! Enjoy your study session.");
}

function cancelActiveHold() {
  if (!state.activeHold) return;
  const center = state.centers.find((c) => c.id === state.activeHold.centerId);
  if (center) {
    const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
    center.availableFlex = Math.min(maxFlex, center.availableFlex + 1);
  }
  state.activeHold = null;
  saveState();
  renderAll();
  showToast("Hold cancelled and flex seat released.");
}

function checkoutActiveSession() {
  if (!state.activeHold) return;
  const center = state.centers.find((c) => c.id === state.activeHold.centerId);
  if (center) {
    const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
    center.availableFlex = Math.min(maxFlex, center.availableFlex + 1);
    center.updatedMinutesAgo = 0;
  }
  state.activeHold = null;
  saveState();
  renderAll();
  showToast("Checked out cleanly! Seat is now live.");
}

function tickHoldTimer() {
  if (!state.activeHold || state.activeHold.status !== "held") return;
  const remainingMs = state.activeHold.expiresAt - Date.now();
  if (remainingMs <= 0) {
    const center = state.centers.find((c) => c.id === state.activeHold.centerId);
    if (center) {
      const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
      center.availableFlex = Math.min(maxFlex, center.availableFlex + 1);
    }
    state.activeHold = null;
    state.strikes += 1;
    saveState();
    renderAll();
    showToast("Hold expired! Seat released (+1 strike).");
    return;
  }
  const timerEl = document.getElementById("hold-countdown");
  if (timerEl) {
    const mins = Math.floor(remainingMs / 60000);
    const secs = Math.floor((remainingMs % 60000) / 1000);
    timerEl.textContent = `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
  }
}

/* ---------------- OWNER REGISTER ---------------- */
function renderOwnerView() {
  els.ownerCenterSelect.innerHTML = state.centers
    .map((c) => `<option value="${c.id}" ${c.id === state.selectedOwnerCenterId ? "selected" : ""}>${c.name}</option>`)
    .join("");

  const center = state.centers.find((c) => c.id === state.selectedOwnerCenterId) || state.centers[0];
  if (!center) return;

  const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);
  const occupiedFlex = Math.max(0, maxFlex - center.availableFlex);
  const pct = maxFlex > 0 ? Math.round((occupiedFlex / maxFlex) * 100) : 0;

  els.ownerLastUpdated.textContent = formatFreshness(center.updatedMinutesAgo);
  els.ownerTotalSeats.textContent = center.totalSeats;
  els.ownerMonthlySeats.textContent = center.monthlyReserved;
  els.ownerFlexSeats.textContent = `${center.availableFlex} / ${maxFlex}`;
  els.ownerOccupancyBar.style.width = `${pct}%`;
  els.directFlexInput.max = maxFlex;
  els.directFlexInput.value = center.availableFlex;

  els.setupTotalSeats.value = center.totalSeats;
  els.setupMonthlySeats.value = center.monthlyReserved;
  els.setupDayPrice.value = center.dayPrice;
  els.setupWeeklyPrice.value = center.weeklyPrice;
  els.setupMonthlyPrice.value = center.monthlyPrice;

  const members = state.members.filter((m) => m.centerId === center.id);
  els.ownerMembersTbody.innerHTML = members.length
    ? members
        .map((m) => {
          const badgeClass =
            m.status === "active" ? "status-green" : m.status === "expiring" ? "status-amber" : "status-red";
          const label = m.status === "active" ? "Active" : m.status === "expiring" ? "Expiring" : "Overdue";
          return `
            <tr>
              <td><strong>${m.name}</strong></td>
              <td>${m.cabin}</td>
              <td><span class="status-pill ${badgeClass}">${label}</span></td>
              <td>
                <button type="button" class="btn btn-secondary" data-remind="${m.name}" style="padding:5px 10px; font-size:0.78rem;">
                  WhatsApp Alert
                </button>
              </td>
            </tr>
          `;
        })
        .join("")
    : `<tr><td colspan="4" style="color:var(--text-muted);">No students registered yet. Add students manually above.</td></tr>`;
}

function adjustOwnerFlex(deltaOrAbsolute, isAbsolute = false) {
  const center = state.centers.find((c) => c.id === state.selectedOwnerCenterId);
  if (!center) return;
  const maxFlex = Math.max(0, center.totalSeats - center.monthlyReserved);

  const next = isAbsolute ? deltaOrAbsolute : center.availableFlex + deltaOrAbsolute;
  center.availableFlex = Math.max(0, Math.min(maxFlex, next));
  center.updatedMinutesAgo = 0;

  saveState();
  renderAll();
  showToast(`Updated ${center.name}: ${center.availableFlex} flex seats free.`);
}

function switchView(viewName) {
  els.roleTabs.forEach((tab) => {
    tab.classList.toggle("is-active", tab.dataset.view === viewName);
  });
  Object.entries(els.views).forEach(([key, section]) => {
    section.classList.toggle("hidden", key !== viewName);
    section.classList.toggle("is-active", key === viewName);
  });
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function renderAll() {
  renderHeroStats();
  renderExplore();
  renderPassView();
  renderOwnerView();
}

// Event Listeners
els.roleTabs.forEach((tab) => {
  tab.addEventListener("click", () => switchView(tab.dataset.view));
});

els.brandHome.addEventListener("click", (e) => {
  e.preventDefault();
  switchView("explore");
});

els.heroSearchForm.addEventListener("submit", (e) => {
  e.preventDefault();
  state.search = els.searchInput.value;
  state.budget = els.budgetSelect.value;
  state.sort = els.sortSelect.value;
  renderExplore();
  els.centersGrid.scrollIntoView({ behavior: "smooth", block: "start" });
});

els.searchInput.addEventListener("input", (e) => {
  state.search = e.target.value;
  renderExplore();
});

els.budgetSelect.addEventListener("change", (e) => {
  state.budget = e.target.value;
  renderExplore();
});

els.sortSelect.addEventListener("change", (e) => {
  state.sort = e.target.value;
  renderExplore();
});

els.filterChips.forEach((chip) => {
  chip.addEventListener("click", () => {
    els.filterChips.forEach((c) => c.classList.remove("is-active"));
    chip.classList.add("is-active");
    state.filter = chip.dataset.filter;
    renderExplore();
  });
});

els.resetFiltersBtn.addEventListener("click", () => {
  state.search = "";
  state.budget = "all";
  state.filter = "all";
  els.searchInput.value = "";
  els.budgetSelect.value = "all";
  els.filterChips.forEach((c) => c.classList.toggle("is-active", c.dataset.filter === "all"));
  renderExplore();
});

els.centersGrid.addEventListener("click", (e) => {
  const btn = e.target.closest("button[data-action]");
  if (!btn) return;
  const { action, id } = btn.dataset;
  if (action === "3d") open3DRoomModal(id);
  if (action === "details") openCenterModal(id);
  if (action === "hold") {
    if (state.activeHold && state.activeHold.centerId === id) {
      switchView("pass");
    } else {
      createSeatHold(id);
    }
  }
});

els.closeModalBtn.addEventListener("click", closeCenterModal);
els.centerModal.addEventListener("click", (e) => {
  if (e.target === els.centerModal) closeCenterModal();
});

els.close3dModalBtn.addEventListener("click", close3DRoomModal);
els.room3dModal.addEventListener("click", (e) => {
  if (e.target === els.room3dModal) close3DRoomModal();
});

els.ownerCenterSelect.addEventListener("change", (e) => {
  state.selectedOwnerCenterId = e.target.value;
  saveState();
  renderOwnerView();
});

els.btnSeatMinus.addEventListener("click", () => adjustOwnerFlex(-1));
els.btnSeatPlus.addEventListener("click", () => adjustOwnerFlex(1));
els.btnDirectSet.addEventListener("click", () => {
  const val = parseInt(els.directFlexInput.value, 10);
  if (!Number.isNaN(val)) adjustOwnerFlex(val, true);
});
els.btnMarkVerified.addEventListener("click", () => adjustOwnerFlex(0));

els.ownerSetupForm.addEventListener("submit", (e) => {
  e.preventDefault();
  const center = state.centers.find((c) => c.id === state.selectedOwnerCenterId);
  if (!center) return;

  const total = Math.max(0, parseInt(els.setupTotalSeats.value, 10) || 0);
  const monthly = Math.min(total, Math.max(0, parseInt(els.setupMonthlySeats.value, 10) || 0));
  const maxFlex = total - monthly;

  center.totalSeats = total;
  center.monthlyReserved = monthly;
  center.availableFlex = maxFlex;
  center.dayPrice = Math.max(0, parseInt(els.setupDayPrice.value, 10) || 0);
  center.weeklyPrice = Math.max(0, parseInt(els.setupWeeklyPrice.value, 10) || 0);
  center.monthlyPrice = Math.max(0, parseInt(els.setupMonthlyPrice.value, 10) || 0);
  center.updatedMinutesAgo = 0;

  saveState();
  renderAll();
  showToast(`Saved capacity & pricing for ${center.name}.`);
});

els.addMemberForm.addEventListener("submit", (e) => {
  e.preventDefault();
  const name = els.memberName.value.trim();
  const cabin = els.memberCabin.value.trim().toUpperCase();
  const status = els.memberStatus.value;
  if (!name || !cabin) return;

  state.members.unshift({
    id: `m-${Date.now()}`,
    centerId: state.selectedOwnerCenterId,
    name,
    cabin,
    status
  });
  els.memberName.value = "";
  els.memberCabin.value = "";
  saveState();
  renderOwnerView();
  showToast(`Added ${name} (${cabin}) to monthly ledger.`);
});

els.ownerMembersTbody.addEventListener("click", (e) => {
  const btn = e.target.closest("button[data-remind]");
  if (!btn) return;
  showToast(`WhatsApp fee reminder queued for ${btn.dataset.remind}.`);
});

renderAll();
setInterval(tickHoldTimer, 1000);
