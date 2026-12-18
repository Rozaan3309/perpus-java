const pages = {
  buku: {
    title: "Koleksi Buku",
    subtitle: "Kelola koleksi dan ketersediaan buku.",
    endpoint: "buku",
    fields: [
      { name: "isbn", label: "ISBN", required: true },
      { name: "judul", label: "Judul buku", required: true },
      { name: "penulis", label: "Penulis", required: true },
      { name: "penerbit", label: "Penerbit" },
      { name: "tahunTerbit", label: "Tahun terbit", type: "number", min: 1, required: true },
      { name: "stok", label: "Stok", type: "number", required: true },
    ],
    columns: [
      ["isbn", "ISBN"],
      ["judul", "Judul buku"],
      ["penulis", "Penulis"],
      ["penerbit", "Penerbit"],
      ["tahunTerbit", "Tahun"],
      ["stok", "Stok"],
    ],
  },
  anggota: {
    title: "Anggota",
    subtitle: "Kelola data anggota perpustakaan.",
    endpoint: "anggota",
    fields: [
      { name: "nomorAnggota", label: "Nomor anggota", required: true },
      { name: "nama", label: "Nama lengkap", required: true },
      { name: "email", label: "Email", type: "email", required: true },
      { name: "noTelepon", label: "Nomor telepon" },
      { name: "alamat", label: "Alamat", full: true },
      { name: "tanggalDaftar", label: "Tanggal daftar", type: "date" },
    ],
    columns: [
      ["nomorAnggota", "Nomor anggota"],
      ["nama", "Nama"],
      ["email", "Email"],
      ["noTelepon", "Nomor telepon"],
      ["tanggalDaftar", "Tanggal daftar"],
    ],
  },
  pustakawan: {
    title: "Pustakawan",
    subtitle: "Kelola data pengelola perpustakaan.",
    endpoint: "pustakawan",
    fields: [
      { name: "nik", label: "NIK", required: true },
      { name: "nama", label: "Nama lengkap", required: true },
      { name: "bagian", label: "Bagian", required: true },
      { name: "subBagian", label: "Subbagian" },
      { name: "noTelepon", label: "Nomor telepon" },
      { name: "email", label: "Email", type: "email" },
    ],
    columns: [
      ["nik", "NIK"],
      ["nama", "Nama"],
      ["bagian", "Bagian"],
      ["subBagian", "Subbagian"],
      ["noTelepon", "Nomor telepon"],
      ["email", "Email"],
    ],
  },
  peminjaman: {
    title: "Peminjaman",
    subtitle: "Catat peminjaman dan pantau batas pengembalian.",
    endpoint: "peminjaman",
    columns: [
      ["nomorPeminjaman", "Nomor"],
      ["anggota.nama", "Anggota"],
      ["buku.judul", "Buku"],
      ["pustakawan.nama", "Pustakawan"],
      ["tanggalPinjam", "Tanggal pinjam"],
      ["tanggalJatuhTempo", "Jatuh tempo"],
      ["status", "Status"],
    ],
  },
  pengembalian: {
    title: "Pengembalian",
    subtitle: "Catat pengembalian buku dan informasi denda.",
    endpoint: "pengembalian",
    columns: [
      ["nomorPengembalian", "Nomor"],
      ["peminjaman.nomorPeminjaman", "Nomor peminjaman"],
      ["anggota.nama", "Anggota"],
      ["buku.judul", "Buku"],
      ["pustakawan.nama", "Pustakawan"],
      ["tanggalPengembalian", "Tanggal kembali"],
      ["status", "Status"],
      ["denda", "Denda"],
    ],
  },
};

const state = {
  activePage: window.location.hash.slice(1) || "dashboard",
  editing: null,
  data: { buku: [], anggota: [], pustakawan: [], peminjaman: [], pengembalian: [] },
  search: "",
};

const titles = { dashboard: "Dashboard" };
Object.keys(pages).forEach((key) => {
  titles[key] = pages[key].title;
});

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

function nestedValue(item, path) {
  return path.split(".").reduce((value, key) => value == null ? "" : value[key], item) ?? "";
}

function formatValue(value, field) {
  if (value === "" || value == null) return "—";
  if (field === "denda") {
    return new Intl.NumberFormat("id-ID", { style: "currency", currency: "IDR", maximumFractionDigits: 0 }).format(value);
  }
  return escapeHtml(value);
}

async function request(path, options = {}) {
  const response = await fetch(`/${path}`, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });
  let result;
  try {
    result = await response.json();
  } catch {
    throw new Error(`Server mengirim respons yang tidak dapat dibaca (HTTP ${response.status}).`);
  }
  if (!response.ok) {
    throw new Error(result?.status?.responseMessage || `Permintaan gagal (HTTP ${response.status}).`);
  }
  return result.data;
}

async function loadData() {
  const entries = Object.keys(pages);
  const results = await Promise.all(entries.map(async (key) => [
    key,
    await request(`${pages[key].endpoint}/getAll`),
  ]));
  results.forEach(([key, data]) => {
    state.data[key] = Array.isArray(data) ? data : [];
  });
}

function showNotice(message, type = "error") {
  document.getElementById("notice").innerHTML =
    `<div class="alert ${type}">${escapeHtml(message)}</div>`;
}

function currentRecord(page, id) {
  return state.data[page].find((item) => String(item.id) === String(id));
}

function fieldInput(field, value = "", options = {}) {
  const required = field.required ? " required" : "";
  const type = field.type || "text";
  const full = field.full ? " full-width" : "";
  const min = type === "number" ? ` min="${field.min ?? 0}"` : "";
  const step = type === "number" ? ' step="1"' : "";
  return `<label class="${full}">${escapeHtml(field.label)}
    <input name="${escapeHtml(field.name)}" type="${type}" value="${escapeHtml(value)}"${required}${min}${step} />
  </label>`;
}

function selectField(name, label, options, selected = "", required = true) {
  const choices = options.map((option) =>
    `<option value="${escapeHtml(option.value)}"${String(option.value) === String(selected) ? " selected" : ""}>${escapeHtml(option.label)}</option>`
  ).join("");
  return `<label>${escapeHtml(label)}
    <select name="${escapeHtml(name)}"${required ? " required" : ""}>
      <option value="">Pilih ${escapeHtml(label.toLowerCase())}</option>${choices}
    </select>
  </label>`;
}

function optionList(items, label) {
  return items.map((item) => ({ value: item.id, label: label(item) }));
}

function transactionFields(page, record) {
  const editing = Boolean(record);
  if (page === "peminjaman") {
    const fields = editing
      ? []
      : [
          selectField("anggotaId", "Anggota", optionList(state.data.anggota, (item) => `${item.nomorAnggota} — ${item.nama}`)),
          selectField("bukuId", "Buku", optionList(state.data.buku.filter((item) => item.stok > 0), (item) => `${item.judul} (stok ${item.stok})`)),
        ];
    const pustakawanId = record?.pustakawan?.id ?? "";
    fields.push(selectField("pustakawanId", "Pustakawan", optionList(state.data.pustakawan, (item) => `${item.nik} — ${item.nama}`), pustakawanId));
    const dueDate = record?.tanggalJatuhTempo || localDateAfter(7);
    fields.push(fieldInput({ name: "tanggalJatuhTempo", label: "Tanggal jatuh tempo", type: "date", required: true }, dueDate));
    return fields.join("");
  }

  if (editing) {
    return selectField(
      "pustakawanId",
      "Pustakawan",
      optionList(state.data.pustakawan, (item) => `${item.nik} — ${item.nama}`),
      record.pustakawan?.id ?? "",
    );
  }
  const activeLoans = state.data.peminjaman.filter((item) => item.status === "DIPINJAM");
  return [
    selectField("peminjamanId", "Peminjaman aktif", optionList(activeLoans, (item) => `${item.nomorPeminjaman} — ${item.anggota?.nama || "Anggota"} / ${item.buku?.judul || "Buku"}`)),
    selectField("pustakawanId", "Pustakawan", optionList(state.data.pustakawan, (item) => `${item.nik} — ${item.nama}`)),
  ].join("");
}

function localDateAfter(days) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  const offset = date.getTimezoneOffset();
  return new Date(date.getTime() - offset * 60000).toISOString().slice(0, 10);
}

function renderDashboard() {
  const books = state.data.buku;
  const loans = state.data.peminjaman;
  const totalStock = books.reduce((total, book) => total + (Number(book.stok) || 0), 0);
  const recentBooks = books.slice(0, 5);
  const stats = [
    ["Total koleksi buku", books.length, "Judul buku terdaftar", "indigo"],
    ["Stok tersedia", totalStock, "Eksemplar dalam koleksi", "mint"],
    ["Anggota aktif", state.data.anggota.length, "Terdaftar di perpustakaan", "peach"],
    ["Peminjaman aktif", loans.filter((loan) => loan.status === "DIPINJAM").length, "Buku sedang dipinjam", "yellow"],
  ];
  return `<div class="welcome-banner">
      <div>
        <span class="banner-kicker">SELAMAT DATANG KEMBALI</span>
        <h2>Perpustakaan yang tertata,<br />pengalaman membaca yang bermakna.</h2>
        <p>Kelola koleksi, anggota, dan transaksi dalam satu tempat.</p>
        <a class="button button-light" href="#buku">Jelajahi koleksi <span>→</span></a>
      </div>
      <div class="banner-art"><div class="sun"></div><div class="book-stack"><i></i><i></i><i></i><i></i></div><div class="plant">♣</div></div>
      <span class="banner-orbit"></span>
    </div>
    <div class="stats-grid">${stats.map(([label, value, note, color]) => `
      <article class="stat-card"><div class="stat-top"><span>${label}</span><span class="stat-icon ${color}">▤</span></div>
      <div class="stat-value">${value}</div><div class="stat-note">${note}</div></article>`).join("")}
    </div>
    <section class="panel recent-panel">
      <div class="panel-heading"><div><h3>Koleksi buku</h3><p>Beberapa buku dari koleksi perpustakaan.</p></div><a class="text-link" href="#buku">Lihat semua <span>→</span></a></div>
      ${table(["JUDUL BUKU", "PENULIS", "ISBN", "TAHUN", "STOK"], recentBooks.map((book) => [
        `<strong>${escapeHtml(book.judul)}</strong>`,
        escapeHtml(book.penulis || "—"),
        escapeHtml(book.isbn || "—"),
        escapeHtml(book.tahunTerbit || "—"),
        `<span class="stock-badge">${escapeHtml(book.stok ?? 0)} tersedia</span>`,
      ]), 5)}
    </section>
    <div class="quick-links">
      <a href="#peminjaman"><span class="quick-icon">⇢</span><span><strong>Catat peminjaman</strong><small>Proses buku yang dipinjam anggota</small></span><b>→</b></a>
      <a href="#pengembalian"><span class="quick-icon violet">⇠</span><span><strong>Catat pengembalian</strong><small>Perbarui status buku kembali</small></span><b>→</b></a>
    </div>`;
}

function table(headers, rows, emptyColumns) {
  return `<div class="table-wrap"><table><thead><tr>${headers.map((header) => `<th>${header}</th>`).join("")}</tr></thead>
    <tbody>${rows.length ? rows.map((cells) => `<tr>${cells.map((cell) => `<td>${cell}</td>`).join("")}</tr>`).join("") : `<tr><td class="empty-state" colspan="${emptyColumns}">Belum ada data untuk ditampilkan.</td></tr>`}</tbody>
  </table></div>`;
}

function renderEditor(page, record) {
  const config = pages[page];
  const isEdit = Boolean(record);
  const fields = config.fields
    ? config.fields.map((field) => fieldInput(
        field,
        record ? (record[field.name] ?? "") : (field.name === "tanggalDaftar" ? localDateAfter(0) : ""),
      )).join("")
    : transactionFields(page, record);
  return `<section class="panel form-panel editor-panel">
    <div class="form-intro"><span class="form-symbol">${isEdit ? "✎" : "＋"}</span><div>
      <h3>${isEdit ? "Ubah" : "Tambah"} ${escapeHtml(config.title.toLowerCase())}</h3>
      <p>${isEdit ? "Perbarui data yang diperlukan." : "Lengkapi informasi berikut untuk menyimpan data."}</p>
    </div></div>
    <form class="form-grid" data-form="${page}" data-id="${record?.id ?? ""}">
      ${fields}
      <div class="form-actions full-width"><button type="button" class="button button-quiet" data-cancel>Batal</button>
      <button type="submit" class="button button-primary">${isEdit ? "Simpan perubahan" : "Simpan"}</button></div>
    </form>
  </section>`;
}

function renderResource(page) {
  const config = pages[page];
  const editingRecord = state.editing?.page === page ? currentRecord(page, state.editing.id) : null;
  const search = state.search.trim().toLocaleLowerCase("id");
  const records = state.data[page].filter((item) => {
    if (!search) return true;
    return config.columns.some(([key]) => String(nestedValue(item, key)).toLocaleLowerCase("id").includes(search));
  });
  const headers = config.columns.map(([, label]) => label.toUpperCase()).concat("AKSI");
  const rows = records.map((item) => {
    const cells = config.columns.map(([key]) => {
      const value = nestedValue(item, key);
      if (key === "status") return `<span class="stock-badge">${escapeHtml(value || "—")}</span>`;
      return formatValue(value, key);
    });
    cells.push(`<div class="actions">
      <button class="icon-button" type="button" title="Ubah" aria-label="Ubah" data-edit="${item.id}">✎</button>
      <button class="icon-button danger" type="button" title="Hapus" aria-label="Hapus" data-delete="${item.id}">×</button>
    </div>`);
    return cells;
  });
  return `${editingRecord || (state.editing?.page === page && state.editing.id === null) ? renderEditor(page, editingRecord) : ""}
    <section class="panel list-panel">
      <div class="toolbar">
        <form class="search-form" data-search-form><span>⌕</span>
          <input name="q" type="search" placeholder="Cari ${escapeHtml(config.title.toLowerCase())}..." value="${escapeHtml(state.search)}" />
          <button type="submit">Cari</button>
        </form>
      </div>
      ${table(headers, rows, headers.length)}
      <div class="table-footer"><b>${records.length}</b> data ditampilkan</div>
    </section>`;
}

function render() {
  const page = state.activePage;
  const isDashboard = page === "dashboard";
  const config = pages[page];
  if (!isDashboard && !config) {
    state.activePage = "dashboard";
    window.location.hash = "dashboard";
    return;
  }
  document.getElementById("breadcrumb-title").textContent = isDashboard ? titles.dashboard : config.title;
  document.getElementById("page-title").textContent = isDashboard ? titles.dashboard : config.title;
  document.getElementById("page-subtitle").textContent = isDashboard ? "Pantau ringkasan aktivitas perpustakaan." : config.subtitle;
  document.getElementById("page-action").innerHTML = isDashboard || (state.editing?.page === page)
    ? ""
    : `<button class="button button-primary" type="button" data-add>＋ Tambah ${escapeHtml(config.title.toLowerCase())}</button>`;
  document.getElementById("page-content").innerHTML = isDashboard
    ? renderDashboard()
    : renderResource(page);
  document.querySelectorAll(".nav-list a[data-page]").forEach((link) => {
    link.classList.toggle("active", link.dataset.page === page);
    if (link.dataset.page === page) link.setAttribute("aria-current", "page");
    else link.removeAttribute("aria-current");
  });
}

function buildPayload(form, page, record) {
  const values = new FormData(form);
  const value = (name) => values.get(name);
  if (page === "peminjaman") {
    const payload = {
      pustakawan: { id: Number(value("pustakawanId")) },
      tanggalJatuhTempo: value("tanggalJatuhTempo"),
    };
    if (!record) {
      payload.anggota = { id: Number(value("anggotaId")) };
      payload.buku = { id: Number(value("bukuId")) };
    }
    return payload;
  }
  if (page === "pengembalian") {
    const payload = { pustakawan: { id: Number(value("pustakawanId")) } };
    if (!record) payload.peminjaman = { id: Number(value("peminjamanId")) };
    return payload;
  }
  const payload = {};
  pages[page].fields.forEach((field) => {
    const fieldValue = value(field.name);
    if (fieldValue === "" || fieldValue == null) return;
    payload[field.name] = field.type === "number" ? Number(fieldValue) : fieldValue;
  });
  return payload;
}

async function saveForm(form) {
  const page = form.dataset.form;
  const id = form.dataset.id;
  const record = id ? currentRecord(page, id) : null;
  const method = record ? "PUT" : "POST";
  const suffix = record ? `update/${id}` : "add";
  await request(`${pages[page].endpoint}/${suffix}`, {
    method,
    body: JSON.stringify(buildPayload(form, page, record)),
  });
  state.editing = null;
  state.search = "";
  await loadData();
  render();
  showNotice(`${pages[page].title} berhasil ${record ? "diperbarui" : "ditambahkan"}.`, "success");
}

async function deleteRecord(page, id) {
  const record = currentRecord(page, id);
  const label = record?.nomorPeminjaman || record?.nomorPengembalian || record?.judul || record?.nama || `data #${id}`;
  if (!window.confirm(`Hapus ${label}?`)) return;
  await request(`${pages[page].endpoint}/deleteById/${id}`, { method: "DELETE" });
  await loadData();
  render();
  showNotice("Data berhasil dihapus.", "success");
}

document.addEventListener("click", async (event) => {
  const target = event.target.closest("[data-add], [data-edit], [data-delete], [data-cancel]");
  if (!target) return;
  document.getElementById("notice").innerHTML = "";
  try {
    if (target.hasAttribute("data-add")) {
      state.editing = { page: state.activePage, id: null };
      render();
    } else if (target.hasAttribute("data-edit")) {
      state.editing = { page: state.activePage, id: target.dataset.edit };
      render();
    } else if (target.hasAttribute("data-delete")) {
      await deleteRecord(state.activePage, target.dataset.delete);
    } else {
      state.editing = null;
      render();
    }
  } catch (error) {
    showNotice(error.message);
  }
});

document.addEventListener("submit", async (event) => {
  if (event.target.matches("[data-search-form]")) {
    event.preventDefault();
    state.search = new FormData(event.target).get("q") || "";
    render();
    return;
  }
  if (!event.target.matches("[data-form]")) return;
  event.preventDefault();
  document.getElementById("notice").innerHTML = "";
  try {
    await saveForm(event.target);
  } catch (error) {
    showNotice(error.message);
  }
});

window.addEventListener("hashchange", () => {
  state.activePage = window.location.hash.slice(1) || "dashboard";
  state.editing = null;
  state.search = "";
  render();
});

async function start() {
  try {
    await loadData();
    render();
  } catch (error) {
    render();
    showNotice(`Gagal memuat data: ${error.message}`);
  }
}

start();
