/**
 * Controller xử lý toàn bộ tương tác giao diện của 5 màn hình (PWA Mobile - Không emoji)
 */

const AppController = {
  data: null,
  currentEditIndex: -1,
  saveFailed: false,

  init() {
    this.data = StorageService.loadData();
    this.renderHome();
    this.setupGlobalEvents();
    this.offerCorruptedDataDownload();
  },

  offerCorruptedDataDownload() {
    const raw = StorageService.corruptedRaw;
    if (raw === null) return;
    if (confirm('Dữ liệu đã lưu bị hỏng nên ứng dụng đang tạm dùng dữ liệu mẫu. Tải bản gốc về máy để khôi phục sau?')) {
      this.downloadJson(raw, 'hobo_tracking_corrupted.json');
    }
  },

  getCurrentSemester() {
    return this.data.semesters.find(s => s.id === this.data.currentSemesterId) || this.data.semesters[0];
  },

  save() {
    const saved = StorageService.saveData(this.data);
    // Chỉ báo ở lần lỗi đầu tiên: kéo thanh trượt gọi save() liên tục
    if (!saved && !this.saveFailed) {
      alert('Chưa lưu được dữ liệu. Thay đổi vừa rồi sẽ mất khi đóng ứng dụng. Hãy xuất file JSON để sao lưu.');
    }
    this.saveFailed = !saved;
    return saved;
  },

  // Thay toàn bộ dữ liệu. Ghi trước rồi mới thay, để lưu thất bại thì dữ liệu hiện tại còn nguyên
  replaceData(next) {
    if (!StorageService.saveData(next)) {
      throw new Error('Không lưu được dữ liệu mới. Dữ liệu hiện tại được giữ nguyên.');
    }
    this.data = next;
    this.saveFailed = false;
    this.renderHome();
  },

  escapeHtml(value) {
    return String(value ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  },

  findPreviousSemester(semesterId) {
    let previous = null;
    for (const s of (this.data.semesters || [])) {
      if (s.id < semesterId && (!previous || s.id > previous.id)) {
        previous = s;
      }
    }
    return previous;
  },

  findPreviousSemesterWithCourses(semesterId) {
    let previous = null;
    let latestOther = null;
    for (const s of (this.data.semesters || [])) {
      if (s.id.toLowerCase() === semesterId.toLowerCase() || !s.courses || s.courses.length === 0) {
        continue;
      }
      if (s.id < semesterId && (!previous || s.id > previous.id)) {
        previous = s;
      }
      if (!latestOther || s.id > latestOther.id) {
        latestOther = s;
      }
    }
    return previous || latestOther;
  },

  // =========================================================================
  // FORM NHẬP LIỆU DÙNG CHUNG
  // =========================================================================
  // fields: { name, label, type: 'text' | 'number' | 'date' | 'select', value, options, ... }
  // onSubmit ném Error thì lỗi hiện ngay trong form và form không đóng
  openForm(config) {
    this.formConfig = config;
    document.getElementById('form-modal-title').innerText = config.title;
    document.getElementById('form-modal-error').innerText = '';
    document.getElementById('form-modal-fields').innerHTML = config.fields.map(f => this.renderFormField(f)).join('');
    document.getElementById('form-modal').classList.add('active');
  },

  renderFormField(f) {
    const id = `form-field-${f.name}`;
    const value = this.escapeHtml(f.value);
    const attrs = ['placeholder', 'min', 'max', 'step']
      .filter(key => f[key] !== undefined)
      .map(key => `${key}="${this.escapeHtml(f[key])}"`)
      .join(' ');
    const control = f.type === 'select'
      ? `<select id="${id}" class="form-control">${f.options.map(o =>
          `<option value="${this.escapeHtml(o.value)}" ${String(o.value) === String(f.value) ? 'selected' : ''}>${this.escapeHtml(o.label)}</option>`
        ).join('')}</select>`
      : `<input type="${f.type || 'text'}" id="${id}" class="form-control" value="${value}" ${attrs}>`;
    return `<div class="form-group"><label for="${id}">${this.escapeHtml(f.label)}</label>${control}</div>`;
  },

  submitForm(event) {
    event?.preventDefault();
    const { fields, onSubmit } = this.formConfig;
    const values = Object.fromEntries(
      fields.map(f => [f.name, String(document.getElementById(`form-field-${f.name}`).value).trim()])
    );
    try {
      onSubmit(values);
      this.closeForm();
    } catch (e) {
      document.getElementById('form-modal-error').innerText = e.message;
    }
  },

  closeForm() {
    document.getElementById('form-modal').classList.remove('active');
  },

  requireText(value, label) {
    if (!value) throw new Error(`${label} không được để trống.`);
    return value;
  },

  requireNumber(value, label, min, max) {
    const number = value === '' ? NaN : Number(value);
    if (!(number >= min && number <= max)) throw new Error(`${label} phải nằm trong khoảng ${min} - ${max}.`);
    return number;
  },

  // Ngày theo giờ địa phương, dạng YYYY-MM-DD
  dateAfterDays(days) {
    const d = new Date();
    d.setDate(d.getDate() + days);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  },

  findAutoKkhtScholarship() {
    return (this.data?.scholarships || []).find(s => s.isAutoKkht) || null;
  },

  // =========================================================================
  // 1. MÀN HÌNH CHÍNH (HOME DASHBOARD)
  // =========================================================================
  renderHome() {
    const sem = this.getCurrentSemester();
    const gpa = CalculationService.calculateSemesterGpa(sem);
    const cpa = CalculationService.calculateCumulativeCpa(this.data.semesters);
    const cumCredits = CalculationService.calculateCumulativeCredits(this.data.semesters);
    const effTp = ProbabilityEstimator.resolveEffectiveTrainingPoint(
      sem.trainingPointCurrent, sem.trainingPointPrevious, this.data.trainingPointStrategy
    );
    const kkhtSch = this.findAutoKkhtScholarship();
    const kkht = ProbabilityEstimator.evaluateKkht(
      gpa, sem.trainingPointCurrent, sem.trainingPointPrevious, this.data.trainingPointStrategy, sem,
      kkhtSch?.historicalCutoffGpa ?? null, kkhtSch?.historicalCutoffTp ?? null
    );

    const homeSemSelect = document.getElementById('home-semester-select');
    if (homeSemSelect) {
      homeSemSelect.innerHTML = this.data.semesters.map(s =>
        `<option value="${this.escapeHtml(s.id)}" ${s.id === sem.id ? 'selected' : ''}>${this.escapeHtml(s.name)}</option>`
      ).join('');
    }

    document.getElementById('home-sem-badge').innerText = `KỲ HIỆN TẠI: ${sem.name.toUpperCase()}`;
    document.getElementById('home-cum-credits').innerText = `Tích lũy: ${cumCredits} TC`;
    document.getElementById('home-gpa').innerText = gpa.toFixed(2);
    document.getElementById('home-cpa').innerText = cpa.toFixed(2);
    document.getElementById('home-tp').innerText = `${effTp} / 100`;

    let likelyText = 'Cần cố gắng thêm';
    if (kkht.A.prob >= 50) likelyText = `Loại A (~${kkht.A.prob}%)`;
    else if (kkht.B.prob >= 50) likelyText = `Loại B (~${kkht.B.prob}%)`;
    else if (kkht.C.prob >= 50) likelyText = `Loại C (~${kkht.C.prob}%)`;
    document.getElementById('home-scholarship').innerText = likelyText;

    const alerts = NotificationService.scan(sem, this.data.scholarships);
    const hasUrgentWarning = alerts.length > 0 && (alerts[0].type === 'DANGER' || alerts[0].type === 'WARNING');
    document.getElementById('home-alert-text').innerText = alerts.length > 0
      ? alerts[0].text
      : 'Tiến độ học tập ổn định, không có hạn nộp nào cận kề.';

    const alertBar = document.getElementById('home-alert-bar');
    if (alertBar && alertBar.classList) {
      alertBar.classList.toggle('is-warning', hasUrgentWarning);
    }
    const alertLabel = document.getElementById('home-alert-label');
    if (alertLabel) {
      alertLabel.innerText = hasUrgentWarning ? 'Cảnh báo:' : 'Nhắc nhở:';
    }

    this.updateLockScreenWidget(gpa, effTp, likelyText, alerts, hasUrgentWarning);
    this.renderHomeGpaTrend();
  },

  updateLockScreenWidget(gpa, effTp, scholarshipRank, alerts, hasUrgentWarning = false) {
    const widgetCard = document.getElementById('lockscreen-widget-card');
    if (!widgetCard) return;

    let themeColor = '#059669';
    let statusText = 'AN TOÀN';
    if (scholarshipRank.includes('Loại B') || scholarshipRank.includes('Loại C')) {
      themeColor = '#D97706';
      statusText = 'CẦN CHÚ Ý';
    } else if (scholarshipRank.includes('Cần cố gắng')) {
      themeColor = '#DC2626';
      statusText = 'NGUY HIỂM';
    }

    widgetCard.style.borderColor = themeColor;
    document.getElementById('widget-status-badge').style.background = themeColor;
    document.getElementById('widget-status-badge').innerText = statusText;
    document.getElementById('widget-gpa').innerText = gpa.toFixed(2);
    document.getElementById('widget-tp').innerText = effTp;
    document.getElementById('widget-scholarship').innerText = scholarshipRank;
    document.getElementById('widget-alert').innerText = alerts.length > 0 ? alerts[0].text : 'Không có hạn nộp cận kề.';
    const widgetAlertBox = document.getElementById('widget-alert-box');
    if (widgetAlertBox && widgetAlertBox.classList) {
      widgetAlertBox.classList.toggle('is-warning', Boolean(hasUrgentWarning));
    }
  },

  renderHomeGpaTrend() {
    const container = document.getElementById('home-gpa-trend-chart');
    if (!container) return;

    const points = this.data.semesters.map(s => ({
      label: s.id,
      gpa: CalculationService.calculateSemesterGpa(s)
    }));

    if (points.length === 0) {
      container.innerHTML = '<div style="font-size:11px; color:#94A3B8;">Chưa có dữ liệu các kỳ.</div>';
      return;
    }

    // Nhiều kỳ thì nới biểu đồ ra và cho cuộn ngang, để nhãn không chồng lên nhau
    const h = 110, padX = 36, padY = 18;
    const w = Math.max(320, padX * 2 + (points.length - 1) * 48);
    const usableW = w - padX * 2;
    const usableH = h - padY * 2;

    const coords = points.map((p, i) => {
      const x = points.length === 1 ? w / 2 : padX + (i / (points.length - 1)) * usableW;
      const y = padY + usableH - (Math.min(4.0, Math.max(0, p.gpa)) / 4.0) * usableH;
      return { ...p, x, y };
    });

    const polyPoints = coords.map(c => `${c.x},${c.y}`).join(' ');
    const circles = coords.map(c => `
      <circle cx="${c.x}" cy="${c.y}" r="4.5" fill="#991B1B" stroke="white" stroke-width="1.5"></circle>
      <text x="${c.x}" y="${c.y - 8}" font-size="10" font-weight="bold" fill="#991B1B" text-anchor="middle">${c.gpa.toFixed(2)}</text>
      <text x="${c.x}" y="${h - 2}" font-size="10" fill="#64748B" text-anchor="middle">${this.escapeHtml(c.label)}</text>
    `).join('');

    container.innerHTML = `
      <svg viewBox="0 0 ${w} ${h}" style="width:${w > 320 ? `${w}px` : '100%'}; height:auto; display:block;">
        <line x1="${padX}" y1="${padY}" x2="${w - padX}" y2="${padY}" stroke="#E2E8F0" stroke-dasharray="3"/>
        <line x1="${padX}" y1="${padY + usableH / 2}" x2="${w - padX}" y2="${padY + usableH / 2}" stroke="#E2E8F0" stroke-dasharray="3"/>
        <line x1="${padX}" y1="${padY + usableH}" x2="${w - padX}" y2="${padY + usableH}" stroke="#CBD5E1"/>
        ${coords.length > 1 ? `<polyline fill="none" stroke="#991B1B" stroke-width="2.5" points="${polyPoints}"/>` : ''}
        ${circles}
      </svg>
    `;
    container.scrollLeft = container.scrollWidth; // Hiện sẵn các kỳ mới nhất
  },

  exportJsonBackup() {
    this.downloadJson(JSON.stringify(this.data, null, 2), 'hobo_tracking_backup.json');
  },

  downloadJson(text, fileName) {
    const blob = new Blob([text], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = fileName;
    a.click();
    URL.revokeObjectURL(url);
  },

  triggerImportJson() {
    const input = document.getElementById('home-import-file');
    if (input) {
      input.value = '';
      input.click();
    }
  },

  importJsonText(jsonText) {
    let imported;
    try {
      imported = JSON.parse(jsonText);
    } catch {
      throw new Error('File JSON không đúng định dạng dữ liệu của Hobo Tracking.');
    }
    if (!StorageService.hasSemesters(imported)) {
      throw new Error('File JSON không chứa học kỳ nào của Hobo Tracking.');
    }
    const seenIds = new Set();
    for (const sem of imported.semesters) {
      if (!sem || typeof sem.id !== 'string' || !sem.id.trim()) {
        throw new Error('File JSON có học kỳ bị thiếu mã.');
      }
      const key = sem.id.trim().toLowerCase();
      if (seenIds.has(key)) {
        throw new Error(`File JSON có mã học kỳ bị trùng: ${sem.id}`);
      }
      seenIds.add(key);
    }
    this.replaceData(StorageService.normalizeData(imported));
    return this.data;
  },

  handleImportJsonFile(input) {
    const file = input?.files?.[0];
    if (!file) return;
    if (!confirm(`Toàn bộ dữ liệu hiện tại sẽ bị thay thế bằng file "${file.name}". Bạn chắc chắn muốn tiếp tục?`)) {
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      try {
        this.importJsonText(String(reader.result || ''));
        alert('Đã khôi phục dữ liệu từ file JSON thành công!');
      } catch (e) {
        alert(e.message);
      }
    };
    reader.readAsText(file, 'UTF-8');
  },

  resetSampleData() {
    if (!confirm('Khôi phục toàn bộ dữ liệu mẫu mặc định?')) return;
    try {
      this.replaceData(StorageService.createSampleData());
      alert('Đã khôi phục dữ liệu mẫu.');
    } catch (e) {
      alert(e.message);
    }
  },

  // =========================================================================
  // 2. MÀN HÌNH CÔNG CỤ TÍNH GPA
  // =========================================================================
  renderGpaScreen() {
    const sem = this.getCurrentSemester();
    const gpa = CalculationService.calculateSemesterGpa(sem);
    const cpa = CalculationService.calculateCumulativeCpa(this.data.semesters);

    document.getElementById('gpa-circle-number').innerText = gpa.toFixed(2);
    document.getElementById('gpa-cpa-badge').innerText = `CPA: ${cpa.toFixed(2)}`;

    let rank = 'Yếu (F)';
    let rankColor = '#DC2626';
    if (gpa >= 3.6) { rank = 'Xuất sắc (A)'; rankColor = '#059669'; }
    else if (gpa >= 3.2) { rank = 'Giỏi (B)'; rankColor = '#2563EB'; }
    else if (gpa >= 2.5) { rank = 'Khá (C)'; rankColor = '#D97706'; }
    else if (gpa >= 2.0) { rank = 'Trung bình (D)'; rankColor = '#475569'; }
    const subEl = document.getElementById('gpa-rank-sub');
    subEl.innerText = rank;
    subEl.style.color = rankColor;

    const semSelect = document.getElementById('gpa-semester-select');
    semSelect.innerHTML = this.data.semesters.map(s =>
      `<option value="${this.escapeHtml(s.id)}" ${s.id === sem.id ? 'selected' : ''}>${this.escapeHtml(s.name)}</option>`
    ).join('');

    const searchKw = (document.getElementById('gpa-search-input')?.value || '').trim().toLowerCase();
    const tbody = document.getElementById('gpa-course-table-body');
    let totalCredits = 0;

    const rows = sem.courses.map((c, idx) => ({ c, idx })).filter(({ c }) => {
      if (c.countInGpa) totalCredits += c.credits;
      if (!searchKw) return true;
      return c.name.toLowerCase().includes(searchKw) || c.code.toLowerCase().includes(searchKw);
    });

    tbody.innerHTML = rows.map(({ c, idx }) => {
      const s10 = CalculationService.getCourseScore10(c);
      const letter = s10 !== null ? CalculationService.convertToLetterGrade(s10) : '-';
      const g4 = s10 !== null ? CalculationService.convertToGrade4(s10) : '-';

      let finalDisplay = '-';
      if (c.finalGrade !== null) {
        finalDisplay = Number(c.finalGrade).toFixed(1);
      } else if (c.expectedFinalGrade !== null && c.expectedFinalGrade !== undefined) {
        finalDisplay = `<span style="color:#D97706">${Number(c.expectedFinalGrade).toFixed(1)}*</span>`;
      }

      return `
        <tr>
          <td>
            <div style="font-weight:700; color:#1E293B;">${this.escapeHtml(c.name)}</div>
            <div style="font-size:11px; color:#64748B;">${this.escapeHtml(c.code)} (${c.credits}TC, ${c.midtermWeight}-${c.finalWeight})</div>
          </td>
          <td style="font-weight:700;">${c.midtermGrade !== null ? Number(c.midtermGrade).toFixed(1) : '-'}</td>
          <td style="font-weight:800; color:#991B1B;">${finalDisplay}</td>
          <td>${s10 !== null ? s10.toFixed(2) : '-'}</td>
          <td style="font-weight:700; color:#1E40AF;">${g4 !== '-' ? `${g4} (${letter})` : '-'}</td>
          <td style="white-space:nowrap;">
            <button class="btn btn-sm btn-outline" onclick="AppController.openEditCourse(${idx})" style="padding:2px 6px; font-size:11px;">Sửa</button>
            <button class="btn btn-sm btn-outline" onclick="AppController.deleteCourse(${idx})" style="padding:2px 6px; font-size:11px; color:#DC2626;">Xóa</button>
          </td>
        </tr>
      `;
    }).join('');

    document.getElementById('gpa-total-credits-badge').innerText = `Tổng TC: ${totalCredits}`;

    const dist = CalculationService.calculateGradeDistribution(sem);
    const distParts = Object.entries(dist).filter(([, count]) => count > 0).map(([k, v]) => `${k} (${v})`);
    document.getElementById('gpa-grade-distribution').innerText = distParts.length > 0
      ? `Phân bố điểm: ${distParts.join(', ')}`
      : 'Phân bố điểm: Chưa có môn đủ điểm';

    const worstCaseSelect = document.getElementById('worst-case-course-select');
    if (worstCaseSelect) {
      worstCaseSelect.innerHTML = sem.courses.filter(c => c.countInGpa).map(c =>
        `<option value="${this.escapeHtml(c.code)}">${this.escapeHtml(c.name)} (${this.escapeHtml(c.code)})</option>`
      ).join('');
    }
  },

  suggestNextSemesterId() {
    const latest = this.data.semesters.map(s => s.id).filter(id => /^\d{4}\.[12]$/.test(id)).sort().pop();
    if (!latest) return `${new Date().getFullYear()}.1`;
    const [year, term] = latest.split('.').map(Number);
    return term === 1 ? `${year}.2` : `${year + 1}.1`;
  },

  promptAddSemester() {
    this.openForm({
      title: 'Thêm học kỳ',
      fields: [{ name: 'id', label: 'Mã học kỳ', value: this.suggestNextSemesterId(), placeholder: 'Ví dụ: 2026.1' }],
      onSubmit: ({ id }) => {
        const cleanId = this.requireText(id.replace(/^kỳ\s*/i, '').trim(), 'Mã học kỳ');
        if (this.data.semesters.some(s => s.id.toLowerCase() === cleanId.toLowerCase())) {
          throw new Error('Học kỳ này đã tồn tại.');
        }
        const previous = this.findPreviousSemester(cleanId);
        this.data.semesters.push(StorageService.normalizeSemester({
          id: cleanId,
          trainingPointPrevious: previous?.trainingPointCurrent
        }));
        this.data.semesters.sort((a, b) => a.id.localeCompare(b.id));
        this.data.currentSemesterId = cleanId;
        this.save();
        this.renderGpaScreen();
        this.renderHome();
      }
    });
  },

  promptRenameSemester() {
    const sem = this.getCurrentSemester();
    this.openForm({
      title: 'Đổi tên học kỳ',
      fields: [{ name: 'name', label: 'Tên hiển thị', value: sem.name }],
      onSubmit: ({ name }) => {
        sem.name = this.requireText(name, 'Tên học kỳ');
        this.save();
        this.renderGpaScreen();
        this.renderHome();
      }
    });
  },

  deleteSemester() {
    const sem = this.getCurrentSemester();
    if (this.data.semesters.length <= 1) {
      alert('Phải còn ít nhất một học kỳ.');
      return;
    }
    if (!confirm(`Xóa "${sem.name}" cùng toàn bộ môn học và hoạt động của kỳ này? Không thể hoàn tác.`)) return;
    this.data.semesters = this.data.semesters.filter(s => s !== sem);
    const next = this.findPreviousSemester(sem.id) || this.data.semesters[0];
    this.data.currentSemesterId = next.id;
    this.save();
    this.renderGpaScreen();
    this.renderHome();
  },

  cloneCoursesFromPreviousSemester() {
    const sem = this.getCurrentSemester();
    const prevSem = this.findPreviousSemesterWithCourses(sem.id);
    if (!prevSem) {
      alert('Không tìm thấy môn học nào ở kỳ trước để sao chép.');
      return;
    }

    if (confirm(`Sao chép ${prevSem.courses.length} môn từ "${prevSem.name}" sang "${sem.name}"? (Điểm thi sẽ để trống để nhập mới)`)) {
      prevSem.courses.forEach(c => {
        if (!sem.courses.some(existing => existing.code === c.code)) {
          sem.courses.push({
            code: c.code,
            name: c.name,
            credits: c.credits,
            midtermWeight: c.midtermWeight,
            finalWeight: c.finalWeight,
            midtermGrade: null,
            finalGrade: null,
            expectedFinalGrade: null,
            countInGpa: c.countInGpa,
            chapters: [],
            homeworks: []
          });
        }
      });
      this.save();
      this.renderGpaScreen();
      this.renderHome();
    }
  },

  handleSimulateWorstCase() {
    const sem = this.getCurrentSemester();
    const courseCode = document.getElementById('worst-case-course-select').value;
    const gradeLevel = document.getElementById('worst-case-grade-select').value;

    const res = CalculationService.simulateWorstCase(sem, courseCode, gradeLevel);
    if (!res) return;

    const box = document.getElementById('worst-case-result-box');
    box.style.display = 'block';
    box.innerHTML = `
      <div style="color:#DC2626; font-weight:800; font-size:13px; margin-bottom:4px;">HẬU QUẢ NẾU RƠI VÀO KỊCH BẢN XẤU:</div>
      <div>Nếu môn <strong>${this.escapeHtml(res.courseName)}</strong> bị <strong>Điểm ${this.escapeHtml(gradeLevel)}</strong>:</div>
      <div style="font-size:15px; margin:6px 0;">GPA kỳ sẽ tụt xuống còn: <strong style="color:#DC2626; font-size:17px;">${res.droppedGpa.toFixed(2)}</strong></div>
      <div style="font-weight:700; color:#B45309; background:#FEF3C7; padding:4px 8px; border-radius:6px; display:inline-block;">
        Hệ quả: ${this.escapeHtml(res.lostScholarship)}
      </div>
    `;
  },

  calculateRequiredFinalExam() {
    const sem = this.getCurrentSemester();
    const target = Number(document.getElementById('gpa-target-objective').value);
    const result = CalculationService.calculateRequiredFinalExamGrades(sem, target);
    const box = document.getElementById('gpa-required-result-box');

    const keys = Object.keys(result);
    if (keys.length === 0) {
      box.innerHTML = 'Không có môn chưa thi nào đã có điểm quá trình để tính điểm cuối kỳ cần đạt.';
      box.style.display = 'block';
      return;
    }

    let html = `<strong>Mục tiêu GPA: ${target.toFixed(2)}</strong><br/>`;
    keys.forEach(code => {
      const c = sem.courses.find(x => x.code === code);
      const score = result[code];
      const safeName = this.escapeHtml(c ? c.name : code);
      const safeCode = this.escapeHtml(code);
      if (score < 0) {
        html += `- ${safeName} (${safeCode}): <span style="color:#DC2626; font-weight:bold;">Cần > 10.0đ (Không thể đạt)</span><br/>`;
      } else {
        html += `- ${safeName} (${safeCode}): Cần tối thiểu <span style="color:#059669; font-weight:bold;">${score.toFixed(1)} điểm</span><br/>`;
      }
    });
    box.innerHTML = html;
    box.style.display = 'block';
  },

  simulateWhatIf() {
    const sem = this.getCurrentSemester();
    const score = Number(document.getElementById('gpa-whatif-score').value);
    try {
      CalculationService.validateScore(score, 'Điểm giả định');
      const simGpa = CalculationService.simulateGpaWithHypotheticalFinalGrade(sem, score);
      document.getElementById('gpa-whatif-result').innerText = `=> GPA kỳ sẽ là: ${simGpa.toFixed(2)}`;
    } catch (e) {
      alert(e.message);
    }
  },

  // =========================================================================
  // 3. MÀN HÌNH THEO DÕI TIẾN ĐỘ
  // =========================================================================
  renderProgressScreen() {
    const sem = this.getCurrentSemester();
    let pendingCount = 0;
    let totalHw = 0;
    let lowestCourse = null;
    let lowestScore = 101;

    sem.courses.forEach(c => {
      if (c.homeworks) {
        totalHw += c.homeworks.length;
        pendingCount += c.homeworks.filter(h => !h.completed).length;
      }
      if (c.chapters && c.chapters.length > 0) {
        const avg = c.chapters.reduce((sum, ch) => sum + ch.understandingLevel, 0) / c.chapters.length;
        if (avg < lowestScore) {
          lowestScore = avg;
          lowestCourse = c;
        }
      }
    });

    document.getElementById('prog-pending-count').innerText = `${pendingCount} bài chưa hoàn thành`;
    document.getElementById('prog-completed-stats').innerText = `Hoàn thành: ${totalHw - pendingCount}/${totalHw}`;
    document.getElementById('prog-lowest-course').innerText = lowestCourse
      ? `${lowestCourse.code}: ${lowestCourse.name} (${Math.round(lowestScore)}%)`
      : 'Chưa có đánh giá';

    const kw = (document.getElementById('prog-search-input')?.value || '').trim().toLowerCase();
    const filterMode = document.getElementById('prog-filter-select')?.value || 'ALL';

    const filteredCourses = sem.courses.map((c, cIdx) => ({ c, cIdx })).filter(({ c }) => {
      if (kw && !c.name.toLowerCase().includes(kw) && !c.code.toLowerCase().includes(kw)) return false;
      const pending = (c.homeworks || []).filter(h => !h.completed).length;
      if (filterMode === 'PENDING_HW' && pending === 0) return false;
      if (filterMode === 'LOW_UNDERSTAND') {
        if (!c.chapters || c.chapters.length === 0) return false;
        const avg = c.chapters.reduce((s, ch) => s + ch.understandingLevel, 0) / c.chapters.length;
        if (avg >= 60) return false;
      }
      return true;
    });

    const container = document.getElementById('prog-courses-list');
    if (filteredCourses.length === 0) {
      container.innerHTML = '<div style="color:#64748B; font-size:12px; text-align:center; padding:16px;">Không có môn học nào khớp bộ lọc.</div>';
      return;
    }

    container.innerHTML = filteredCourses.map(({ c, cIdx }) => {
      const chaptersHtml = (c.chapters || []).map((ch, chIdx) => `
        <div style="margin-bottom:8px;">
          <div style="display:flex; justify-content:space-between; align-items:center; font-size:12px; font-weight:600; margin-bottom:2px;">
            <span>${this.escapeHtml(ch.name)}</span>
            <div style="display:flex; align-items:center; gap:8px;">
              <span style="color:#059669; font-weight:bold;" id="chap-val-${cIdx}-${chIdx}">${Math.round(ch.understandingLevel)}%</span>
              <button onclick="AppController.deleteChapter(${cIdx}, ${chIdx})" style="background:none; border:none; color:#DC2626; font-size:11px; cursor:pointer;">Xóa</button>
            </div>
          </div>
          <input type="range" min="0" max="100" value="${ch.understandingLevel}"
                 oninput="AppController.updateChapterUnderstanding(${cIdx}, ${chIdx}, this.value)">
        </div>
      `).join('') || '<div style="font-size:11px; color:#94A3B8; font-style:italic;">Chưa có chương nào.</div>';

      const homeworksHtml = (c.homeworks || []).map((hw, hIdx) => {
        let isOverdue = false;
        let isNear = false;
        if (!hw.completed && hw.dueDate) {
          const diff = NotificationService.daysUntilDue(hw.dueDate);
          if (diff !== null) {
            if (diff < 0) isOverdue = true;
            else if (diff <= 1) isNear = true;
          }
        }

        let bgStyle = 'background:#F8FAFC; border:1px solid #E2E8F0;';
        let badgeHtml = `<span style="font-size:11px; color:#64748B; background:#E2E8F0; padding:2px 6px; border-radius:10px;">${this.escapeHtml(hw.dueDate || '')}</span>`;
        if (isOverdue) {
          bgStyle = 'background:#FEE2E2; border:1px solid #FECACA;';
          badgeHtml = `<span style="font-size:11px; color:white; background:#DC2626; padding:2px 6px; border-radius:10px; font-weight:bold;">Quá hạn</span>`;
        } else if (isNear) {
          bgStyle = 'background:#FEF3C7; border:1px solid #FDE68A;';
          badgeHtml = `<span style="font-size:11px; color:#92400E; background:#FDE68A; padding:2px 6px; border-radius:10px; font-weight:bold;">Sắp hạn</span>`;
        }

        return `
          <div style="display:flex; align-items:center; justify-content:space-between; padding:6px 8px; border-radius:8px; margin-bottom:4px; ${bgStyle}">
            <label style="display:flex; align-items:center; gap:8px; font-size:13px; cursor:pointer; flex:1;">
              <input type="checkbox" ${hw.completed ? 'checked' : ''} onchange="AppController.toggleHomework(${cIdx}, ${hIdx})">
              <span style="${hw.completed ? 'text-decoration:line-through; color:#94A3B8;' : 'font-weight:600;'}">${this.escapeHtml(hw.title)}</span>
            </label>
            <div style="display:flex; align-items:center; gap:6px;">
              ${badgeHtml}
              <button onclick="AppController.deleteHomework(${cIdx}, ${hIdx})" style="background:none; border:none; color:#DC2626; font-size:11px; cursor:pointer;">Xóa</button>
            </div>
          </div>
        `;
      }).join('') || '<div style="font-size:11px; color:#94A3B8; font-style:italic;">Không có bài tập nào.</div>';

      return `
        <div class="card" style="margin-bottom:12px; border-left:4px solid #991B1B;">
          <div style="font-weight:800; font-size:14px; margin-bottom:10px;">${this.escapeHtml(c.code)} : ${this.escapeHtml(c.name)}</div>

          <div style="background:#F8FAFC; border:1px solid #E2E8F0; border-radius:10px; padding:10px; margin-bottom:10px;">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
              <span style="font-size:12px; font-weight:700; color:#334155;">Đánh giá mức độ hiểu bài</span>
              <button class="btn btn-sm btn-outline" onclick="AppController.promptAddChapter(${cIdx})" style="padding:2px 8px; font-size:11px;">+ Chương</button>
            </div>
            ${chaptersHtml}
          </div>

          <div style="background:#F8FAFC; border:1px solid #E2E8F0; border-radius:10px; padding:10px;">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
              <span style="font-size:12px; font-weight:700; color:#334155;">Bài tập về nhà</span>
              <button class="btn btn-sm btn-outline" onclick="AppController.promptAddHomework(${cIdx})" style="padding:2px 8px; font-size:11px;">+ BTVN</button>
            </div>
            ${homeworksHtml}
          </div>
        </div>
      `;
    }).join('');
  },

  updateChapterUnderstanding(cIdx, chIdx, val) {
    const sem = this.getCurrentSemester();
    sem.courses[cIdx].chapters[chIdx].understandingLevel = Number(val);
    document.getElementById(`chap-val-${cIdx}-${chIdx}`).innerText = `${val}%`;
    this.updateProgressLowestSummary(sem);
    this.save();
  },

  updateProgressLowestSummary(sem) {
    let lowestCourse = null;
    let lowestScore = 101;
    (sem?.courses || []).forEach(c => {
      if (c.chapters && c.chapters.length > 0) {
        const avg = c.chapters.reduce((sum, ch) => sum + ch.understandingLevel, 0) / c.chapters.length;
        if (avg < lowestScore) {
          lowestScore = avg;
          lowestCourse = c;
        }
      }
    });
    const el = document.getElementById('prog-lowest-course');
    if (el) {
      el.innerText = lowestCourse
        ? `${lowestCourse.code}: ${lowestCourse.name} (${Math.round(lowestScore)}%)`
        : 'Chưa có đánh giá';
    }
  },

  deleteChapter(cIdx, chIdx) {
    const sem = this.getCurrentSemester();
    sem.courses[cIdx].chapters.splice(chIdx, 1);
    this.save();
    this.renderProgressScreen();
  },

  toggleHomework(cIdx, hIdx) {
    const sem = this.getCurrentSemester();
    sem.courses[cIdx].homeworks[hIdx].completed = !sem.courses[cIdx].homeworks[hIdx].completed;
    this.save();
    this.renderProgressScreen();
    this.renderHome();
  },

  deleteHomework(cIdx, hIdx) {
    const sem = this.getCurrentSemester();
    sem.courses[cIdx].homeworks.splice(hIdx, 1);
    this.save();
    this.renderProgressScreen();
    this.renderHome();
  },

  promptAddChapter(cIdx) {
    const course = this.getCurrentSemester().courses[cIdx];
    this.openForm({
      title: `Thêm chương: ${course.name}`,
      fields: [
        { name: 'name', label: 'Tên chương', placeholder: 'Ví dụ: Chương III: Không gian Euclid' },
        { name: 'level', label: 'Mức hiểu bài (%)', type: 'number', value: 50, min: 0, max: 100 }
      ],
      onSubmit: ({ name, level }) => {
        this.requireText(name, 'Tên chương');
        const understandingLevel = this.requireNumber(level, 'Mức hiểu bài', 0, 100);
        (course.chapters ??= []).push({ id: 'c_' + Date.now(), name, understandingLevel });
        this.save();
        this.renderProgressScreen();
      }
    });
  },

  promptAddHomework(cIdx) {
    const course = this.getCurrentSemester().courses[cIdx];
    this.openForm({
      title: `Thêm bài tập: ${course.name}`,
      fields: [
        { name: 'title', label: 'Tên bài tập', placeholder: 'Ví dụ: Hoàn thành SBT 3.4.2' },
        { name: 'dueDate', label: 'Hạn nộp', type: 'date', value: this.dateAfterDays(2) }
      ],
      onSubmit: ({ title, dueDate }) => {
        this.requireText(title, 'Tên bài tập');
        (course.homeworks ??= []).push({ id: 'hw_' + Date.now(), title, dueDate, completed: false });
        this.save();
        this.renderProgressScreen();
        this.renderHome();
      }
    });
  },

  // =========================================================================
  // 4. MÀN HÌNH ĐIỂM RÈN LUYỆN
  // =========================================================================
  renderTrainingScreen() {
    const sem = this.getCurrentSemester();
    const cur = sem.trainingPointCurrent;
    const target = sem.targetTrainingPoint;

    document.getElementById('tp-score-ratio').innerText = `${cur} / 100`;
    document.getElementById('tp-progress-fill').style.width = `${Math.min(100, cur)}%`;
    document.getElementById('tp-input-current').value = cur;
    document.getElementById('tp-input-prev').value = sem.trainingPointPrevious;
    document.getElementById('tp-input-target').value = target;

    const notifBox = document.getElementById('tp-notifications-list');
    notifBox.innerHTML = (sem.notifications || []).map(n => `
      <div style="font-size:12px; color:#334155; margin-bottom:4px; line-height:1.4;">- ${this.escapeHtml(n)}</div>
    `).join('') || '<div style="font-size:11px; color:#94A3B8;">Không có thông báo mới.</div>';

    this.renderCriteriaBars(sem);

    const missing = Math.max(0, target - cur);
    const missingTitle = document.getElementById('tp-missing-title');
    if (missing === 0) {
      missingTitle.innerText = `Đã đạt điểm mục tiêu (${target}đ)`;
      missingTitle.style.color = '#059669';
    } else {
      missingTitle.innerText = `Thiếu ${missing} điểm để đạt mục tiêu (${target}đ)`;
      missingTitle.style.color = '#DC2626';
    }

    const unparticipated = (sem.activities || []).filter(a => !a.participated);
    unparticipated.sort((a, b) => (b.points / (b.estimatedHours || 1)) - (a.points / (a.estimatedHours || 1)));

    const sugBox = document.getElementById('tp-suggested-activities');
    const hiddenCount = Math.max(0, unparticipated.length - 5);
    sugBox.innerHTML = unparticipated.slice(0, 5).map(act => `
      <div style="display:flex; align-items:center; justify-content:space-between; background:white; border:1px solid #FECACA; padding:8px 10px; border-radius:8px; margin-bottom:6px; gap:8px;">
        <div style="flex:1;">
          <div style="font-weight:700; font-size:13px; color:#1E293B;">${this.escapeHtml(act.name)}</div>
          <div style="font-size:11px; color:#64748B;">Thời gian: ~${act.estimatedHours || 2}h | ${this.escapeHtml(act.date)}</div>
        </div>
        <div style="display:flex; align-items:center; gap:6px;">
          <span style="background:#FEE2E2; color:#991B1B; font-weight:bold; font-size:12px; padding:2px 8px; border-radius:12px;">+${act.points}đ</span>
          <button class="btn btn-sm btn-primary" onclick="AppController.markActivityParticipated('${this.escapeHtml(act.id)}')">Tham gia</button>
        </div>
      </div>
    `).join('') || '<div style="font-size:11px; color:#64748B; font-style:italic;">Không còn hoạt động dự định nào.</div>';
    if (hiddenCount > 0) {
      sugBox.innerHTML += `<div style="font-size:11px; color:#64748B;">Còn ${hiddenCount} hoạt động dự định khác trong danh sách bên dưới.</div>`;
    }

    const filter = document.getElementById('tp-activity-filter')?.value || 'ALL';
    const group = document.getElementById('tp-group-filter')?.value || 'ALL';
    const keyword = (document.getElementById('tp-activity-search')?.value || '').trim().toLowerCase();
    const filteredActs = (sem.activities || []).filter(act => {
      if (filter === 'DONE' && !act.participated) return false;
      if (filter === 'PLANNED' && act.participated) return false;
      if (group !== 'ALL' && String(act.criteriaGroupId) !== group) return false;
      return act.name.toLowerCase().includes(keyword);
    });

    const allBox = document.getElementById('tp-all-activities-list');
    allBox.innerHTML = filteredActs.map(act => `
      <div style="display:flex; justify-content:space-between; align-items:center; padding:8px 10px; background:#F8FAFC; border:1px solid #E2E8F0; border-radius:8px; margin-bottom:6px; gap:8px;">
        <div style="flex:1;">
          <div style="font-weight:600; font-size:12px;">${this.escapeHtml(act.name)}</div>
          <div style="font-size:11px; color:#64748B;">+${act.points}đ | ${this.escapeHtml(RegulationsConfig.CRITERIA_GROUPS.find(g => g.id === act.criteriaGroupId)?.name)} | ${this.escapeHtml(act.date)} | ${act.participated ? '<span style="color:#059669; font-weight:bold;">Đã tham gia</span>' : '<span style="color:#D97706;">Dự định</span>'}</div>
        </div>
        <div style="display:flex; gap:6px;">
          <button class="btn btn-sm ${act.participated ? 'btn-secondary' : 'btn-success'}" onclick="AppController.toggleActivityStatus('${this.escapeHtml(act.id)}')">
            ${act.participated ? 'Đã tham gia' : 'Tham gia'}
          </button>
          <button class="btn btn-sm btn-outline" style="color:#DC2626;" onclick="AppController.deleteActivity('${this.escapeHtml(act.id)}')">Xóa</button>
        </div>
      </div>
    `).join('') || '<div style="font-size:11px; color:#94A3B8; font-style:italic;">Không có hoạt động nào khớp.</div>';
  },

  saveTrainingPointInputs() {
    const cur = Number(document.getElementById('tp-input-current').value);
    const prev = Number(document.getElementById('tp-input-prev').value);
    const target = Number(document.getElementById('tp-input-target').value);
    if (isNaN(cur) || cur < 0 || cur > 100 || isNaN(prev) || prev < 0 || prev > 100 || isNaN(target) || target < 0 || target > 100) {
      alert('Điểm rèn luyện phải nằm trong khoảng 0 - 100.');
      return;
    }
    const sem = this.getCurrentSemester();
    sem.trainingPointCurrent = Math.round(cur);
    sem.trainingPointPrevious = Math.round(prev);
    sem.targetTrainingPoint = Math.round(target);
    this.save();
    this.renderTrainingScreen();
    this.renderHome();
  },

  calculateGroupScores(semesterOrTotal) {
    if (semesterOrTotal && typeof semesterOrTotal === 'object') {
      return CalculationService.calculateCriteriaGroupScores(semesterOrTotal);
    }
    return CalculationService.calculateCriteriaGroupScores({ trainingPointCurrent: Number(semesterOrTotal) || 0, activities: [] });
  },

  renderCriteriaBars(semester) {
    const groups = this.calculateGroupScores(semester);
    const pieContainer = document.getElementById('tp-pie-container');
    pieContainer.innerHTML = groups.map(g => {
      const pct = Math.round((g.score / g.max) * 100);
      return `
        <div style="margin-bottom:8px;">
          <div style="display:flex; justify-content:space-between; font-size:11px; font-weight:700; margin-bottom:2px;">
            <span style="color:#334155;">${g.name}</span>
            <span style="color:${g.color};">${g.score} / ${g.max}đ</span>
          </div>
          <div style="width:100%; height:8px; background:#E2E8F0; border-radius:6px; overflow:hidden;">
            <div style="width:${pct}%; height:100%; background:${g.color};"></div>
          </div>
        </div>
      `;
    }).join('');
  },

  // Ghi nhận tham gia và nhớ số điểm thực sự đã cộng, để khi hủy chỉ trừ lại đúng số đó
  joinActivity(sem, act, countPoints) {
    const credited = countPoints ? Math.min(act.points, Math.max(0, 100 - sem.trainingPointCurrent)) : 0;
    act.participated = true;
    act.creditedPoints = credited;
    sem.trainingPointCurrent += credited;
    return credited;
  },

  leaveActivity(sem, act) {
    // Dữ liệu cũ chưa lưu creditedPoints thì coi như đã cộng đủ điểm
    sem.trainingPointCurrent = Math.max(0, sem.trainingPointCurrent - (act.creditedPoints ?? act.points));
    act.participated = false;
    delete act.creditedPoints;
  },

  markActivityParticipated(id) {
    const sem = this.getCurrentSemester();
    const act = sem.activities.find(a => a.id === id);
    if (!act) return;

    const dup = act.criterionSubCode && sem.activities.some(
      other => other.id !== act.id && other.participated && other.criterionSubCode === act.criterionSubCode
    );
    if (dup) {
      alert('Cảnh báo trùng tiêu chí: Hoạt động này không được cộng thêm điểm do trùng tiêu chí đã tham gia.');
      this.joinActivity(sem, act, false);
      this.save();
      this.renderTrainingScreen();
      return;
    }

    const credited = this.joinActivity(sem, act, true);
    this.save();
    this.renderTrainingScreen();
    this.renderHome();
    alert(`Đã ghi nhận tham gia "${act.name}" (+${credited}đ).`);
  },

  toggleActivityStatus(id) {
    const sem = this.getCurrentSemester();
    const act = sem.activities.find(a => a.id === id);
    if (!act) return;

    if (act.participated) {
      this.leaveActivity(sem, act);
      this.save();
      this.renderTrainingScreen();
      this.renderHome();
    } else {
      this.markActivityParticipated(id);
    }
  },

  deleteActivity(id) {
    const sem = this.getCurrentSemester();
    const idx = sem.activities.findIndex(a => a.id === id);
    if (idx < 0) return;
    if (sem.activities[idx].participated) {
      this.leaveActivity(sem, sem.activities[idx]);
    }
    sem.activities.splice(idx, 1);
    this.save();
    this.renderTrainingScreen();
    this.renderHome();
  },

  promptAddNewActivity() {
    const sem = this.getCurrentSemester();
    this.openForm({
      title: 'Thêm hoạt động ngoại khóa',
      fields: [
        { name: 'name', label: 'Tên hoạt động' },
        { name: 'group', label: 'Nhóm tiêu chí', type: 'select', value: 5,
          options: RegulationsConfig.CRITERIA_GROUPS.map(g => ({ value: g.id, label: `${g.name} (tối đa ${g.max}đ)` })) },
        { name: 'points', label: 'Điểm cộng', type: 'number', value: 3, min: 1, max: 100 },
        { name: 'date', label: 'Ngày diễn ra', type: 'date', value: this.dateAfterDays(7) },
        { name: 'hours', label: 'Số giờ dự kiến', type: 'number', value: 2, min: 1, max: 100 }
      ],
      onSubmit: ({ name, group, points, date, hours }) => {
        this.requireText(name, 'Tên hoạt động');
        const newAct = {
          id: 'act_' + Date.now(),
          name,
          points: Math.round(this.requireNumber(points, 'Điểm cộng', 1, 100)),
          criteriaGroupId: Number(group),
          criterionSubCode: 'SUB_' + Date.now(),
          date,
          participated: false,
          estimatedHours: Math.round(this.requireNumber(hours, 'Số giờ', 1, 100))
        };
        (sem.activities ??= []).push(newAct);
        (sem.notifications ??= []).unshift(`Bổ sung hoạt động "${newAct.name}" (+${newAct.points} điểm)`);
        this.save();
        this.renderTrainingScreen();
        this.renderHome();
      }
    });
  },

  openSelfGradingModal() {
    const sem = this.getCurrentSemester();
    const groups = this.calculateGroupScores(sem);
    document.getElementById('self-grade-inputs').innerHTML = groups.map(g => `
      <div class="form-group">
        <label>${g.name} (Tối đa ${g.max}đ):</label>
        <input type="number" id="sg-group-${g.id}" class="form-control" value="${g.score}" min="0" max="${g.max}">
      </div>
    `).join('');
    document.getElementById('self-grade-modal').classList.add('active');
  },

  closeSelfGradingModal() {
    document.getElementById('self-grade-modal').classList.remove('active');
  },

  applySelfGrading() {
    let total = 0;
    for (const g of RegulationsConfig.CRITERIA_GROUPS) {
      const val = Number(document.getElementById(`sg-group-${g.id}`).value) || 0;
      total += Math.max(0, Math.min(g.max, val));
    }
    const sem = this.getCurrentSemester();
    sem.trainingPointCurrent = Math.min(100, Math.round(total));
    this.save();
    this.closeSelfGradingModal();
    this.renderTrainingScreen();
    this.renderHome();
  },

  // =========================================================================
  // 5. MÀN HÌNH HỌC BỔNG VÀ DỰ BÁO
  // =========================================================================
  renderScholarshipScreen() {
    const sem = this.getCurrentSemester();
    const gpa = CalculationService.calculateSemesterGpa(sem);
    const effTp = ProbabilityEstimator.resolveEffectiveTrainingPoint(
      sem.trainingPointCurrent, sem.trainingPointPrevious, this.data.trainingPointStrategy
    );
    const kkhtSch = this.findAutoKkhtScholarship();
    const kkht = ProbabilityEstimator.evaluateKkht(
      gpa, sem.trainingPointCurrent, sem.trainingPointPrevious, this.data.trainingPointStrategy, sem,
      kkhtSch?.historicalCutoffGpa ?? null, kkhtSch?.historicalCutoffTp ?? null
    );

    const strategySelect = document.getElementById('sch-tp-strategy-select');
    if (strategySelect) strategySelect.value = this.data.trainingPointStrategy;

    const detailTitle = document.getElementById('sch-detail-title');
    if (detailTitle) detailTitle.innerText = `Học bổng KKHT - ${sem.name}`;

    const benchGpaInput = document.getElementById('sch-benchmark-gpa');
    if (benchGpaInput && kkhtSch?.historicalCutoffGpa !== null && kkhtSch?.historicalCutoffGpa !== undefined) {
      benchGpaInput.value = Number(kkhtSch.historicalCutoffGpa).toFixed(2);
    }
    const benchTpInput = document.getElementById('sch-benchmark-tp');
    if (benchTpInput && kkhtSch?.historicalCutoffTp !== null && kkhtSch?.historicalCutoffTp !== undefined) {
      benchTpInput.value = kkhtSch.historicalCutoffTp;
    }

    const listEl = document.getElementById('sch-list-container');
    listEl.innerHTML = this.data.scholarships.map(s => {
      const prob = s.isAutoKkht
        ? Math.max(kkht.A.prob, Math.max(kkht.B.prob, kkht.C.prob))
        : ProbabilityEstimator.estimateProbability(gpa, effTp, s.minGpa, s.minTrainingPoint, s.historicalCutoffGpa, s.historicalCutoffTp);

      const safeSchId = this.escapeHtml(s.id);
      const docsHtml = (s.documents || []).map((doc, docIdx) => `
        <label style="display:flex; align-items:center; gap:8px; font-size:12px; margin-top:4px; cursor:pointer;">
          <input type="checkbox" ${doc.checked ? 'checked' : ''} onchange="AppController.toggleScholarshipDoc('${safeSchId}', ${docIdx})">
          <span style="${doc.checked ? 'text-decoration:line-through; color:#94A3B8;' : 'color:#334155; font-weight:500;'}">${this.escapeHtml(doc.title)}</span>
        </label>
      `).join('');

      return `
        <div class="card" style="margin-bottom:12px; ${s.isAutoKkht ? 'border:2px solid #991B1B; background:#FEF2F2;' : ''}">
          <div style="display:flex; justify-content:space-between; align-items:center; gap:8px;">
            <div style="flex:1;">
              <div style="font-weight:700; font-size:14px; color:#1E293B;">${this.escapeHtml(s.name)}</div>
              <div style="font-size:11px; color:#64748B;">Hạn: ${this.escapeHtml(s.deadline)} | Yêu cầu: GPA >= ${s.minGpa}, ĐRL >= ${s.minTrainingPoint}</div>
            </div>
            <div style="display:flex; align-items:center; gap:6px;">
              <div style="background:${prob >= 70 ? '#D1FAE5' : '#E2E8F0'}; color:${prob >= 70 ? '#065F46' : '#334155'}; font-size:14px; font-weight:900; padding:4px 10px; border-radius:10px;">
                ${prob}%
              </div>
              <button class="btn btn-sm btn-outline" style="padding:3px 6px; font-size:11px;" onclick="AppController.promptEditScholarship('${safeSchId}')">Sửa</button>
              ${!s.isAutoKkht ? `<button class="btn btn-sm btn-outline" style="color:#DC2626; padding:3px 6px; font-size:11px;" onclick="AppController.deleteScholarship('${safeSchId}')">Xóa</button>` : ''}
            </div>
          </div>

          <div style="margin-top:10px; padding-top:8px; border-top:1px dashed #CBD5E1;">
            <div style="display:flex; justify-content:space-between; align-items:center;">
              <span style="font-size:11px; font-weight:800; color:#475569;">CHECKLIST HỒ SƠ &amp; GIẤY TỜ:</span>
              <div style="display:flex; align-items:center; gap:6px;">
                <span style="font-size:10px; color:#DC2626; font-weight:bold;">Xin bảng điểm trước 7 ngày</span>
                <button class="btn btn-sm btn-outline" style="padding:1px 6px; font-size:10px;" onclick="AppController.promptAddScholarshipDoc('${safeSchId}')">+ Giấy tờ</button>
              </div>
            </div>
            <div style="margin-top:4px;">${docsHtml}</div>
          </div>
        </div>
      `;
    }).join('');

    document.getElementById('sch-detail-gpa').innerText = gpa.toFixed(2);
    document.getElementById('sch-detail-tp').innerText = effTp;

    document.getElementById('sch-check-a-gpa').innerHTML = kkht.A.eligibleGpa ? '<span style="color:#059669; font-weight:bold;">✓ (>= 3.6)</span>' : `<span style="color:#DC2626; font-weight:bold;">✗ (Thiếu ${kkht.A.missingGpa})</span>`;
    document.getElementById('sch-check-a-tp').innerHTML = kkht.A.eligibleTp ? '<span style="color:#059669; font-weight:bold;">✓ (>= 90)</span>' : `<span style="color:#DC2626; font-weight:bold;">✗ (Thiếu ${kkht.A.missingTp}đ)</span>`;
    document.getElementById('sch-prob-a').innerText = `${kkht.A.prob}%`;

    document.getElementById('sch-check-b-gpa').innerHTML = kkht.B.eligibleGpa ? '<span style="color:#059669; font-weight:bold;">✓ (>= 3.2)</span>' : `<span style="color:#DC2626; font-weight:bold;">✗ (Thiếu ${kkht.B.missingGpa})</span>`;
    document.getElementById('sch-check-b-tp').innerHTML = kkht.B.eligibleTp ? '<span style="color:#059669; font-weight:bold;">✓ (>= 80)</span>' : `<span style="color:#DC2626; font-weight:bold;">✗ (Thiếu ${kkht.B.missingTp}đ)</span>`;
    document.getElementById('sch-prob-b').innerText = `${kkht.B.prob}%`;

    document.getElementById('sch-check-c-gpa').innerHTML = kkht.C.eligibleGpa ? '<span style="color:#059669; font-weight:bold;">✓ (>= 2.5)</span>' : `<span style="color:#DC2626; font-weight:bold;">✗ (Thiếu ${kkht.C.missingGpa})</span>`;
    document.getElementById('sch-check-c-tp').innerHTML = kkht.C.eligibleTp ? '<span style="color:#059669; font-weight:bold;">✓ (>= 70)</span>' : `<span style="color:#DC2626; font-weight:bold;">✗ (Thiếu ${kkht.C.missingTp}đ)</span>`;
    document.getElementById('sch-prob-c').innerText = `${kkht.C.prob}%`;

    document.getElementById('sch-conclusion-text').innerText = kkht.conclusionText;
    document.getElementById('sch-action-advice').innerText = kkht.actionSuggestion;
  },

  toggleScholarshipDoc(schId, docIdx) {
    const sch = this.data.scholarships.find(s => s.id === schId);
    if (sch && sch.documents && sch.documents[docIdx]) {
      sch.documents[docIdx].checked = !sch.documents[docIdx].checked;
      this.save();
      this.renderScholarshipScreen();
    }
  },

  promptAddScholarshipDoc(schId) {
    const sch = this.data.scholarships.find(s => s.id === schId);
    if (!sch) return;
    this.openForm({
      title: `Thêm giấy tờ: ${sch.name}`,
      fields: [{ name: 'title', label: 'Tên giấy tờ cần chuẩn bị' }],
      onSubmit: ({ title }) => {
        this.requireText(title, 'Tên giấy tờ');
        (sch.documents ??= []).push({ id: 'd_' + Date.now(), title, checked: false });
        this.save();
        this.renderScholarshipScreen();
      }
    });
  },

  scholarshipFields(sch) {
    return [
      { name: 'name', label: 'Tên học bổng', value: sch.name, placeholder: 'Ví dụ: Học bổng Samsung' },
      { name: 'deadline', label: 'Hạn nộp', value: sch.deadline, placeholder: 'Ví dụ: T8/2027' },
      { name: 'minGpa', label: 'GPA tối thiểu (0 - 4)', type: 'number', value: sch.minGpa, min: 0, max: 4, step: 0.01 },
      { name: 'minTp', label: 'ĐRL tối thiểu (0 - 100)', type: 'number', value: sch.minTrainingPoint, min: 0, max: 100 }
    ];
  },

  readScholarship({ name, deadline, minGpa, minTp }) {
    return {
      name: this.requireText(name, 'Tên học bổng'),
      deadline,
      minGpa: this.requireNumber(minGpa, 'GPA tối thiểu', 0, 4),
      minTrainingPoint: Math.round(this.requireNumber(minTp, 'ĐRL tối thiểu', 0, 100))
    };
  },

  promptAddScholarship() {
    this.openForm({
      title: 'Thêm học bổng',
      fields: this.scholarshipFields({ name: '', deadline: '', minGpa: 3.2, minTrainingPoint: 80 }),
      onSubmit: (values) => {
        this.data.scholarships.push({
          id: 'sch_' + Date.now(),
          ...this.readScholarship(values),
          description: '',
          isAutoKkht: false,
          documents: [
            { id: 'd_' + Date.now(), title: 'Bảng điểm chính thức (Xin trước 7 ngày)', checked: false }
          ]
        });
        this.save();
        this.renderScholarshipScreen();
      }
    });
  },

  promptEditScholarship(schId) {
    const sch = this.data.scholarships.find(s => s.id === schId);
    if (!sch) return;
    this.openForm({
      title: 'Sửa học bổng',
      fields: this.scholarshipFields(sch),
      onSubmit: (values) => {
        Object.assign(sch, this.readScholarship(values));
        this.save();
        this.renderScholarshipScreen();
        this.renderHome();
      }
    });
  },

  applyBenchmarkInputs() {
    const gpa = Number(document.getElementById('sch-benchmark-gpa').value);
    const tp = Number(document.getElementById('sch-benchmark-tp').value);
    try {
      CalculationService.validateGpa(gpa, 'Điểm chuẩn GPA');
      CalculationService.validateTrainingPoint(tp, 'Điểm chuẩn ĐRL');
    } catch (e) {
      alert(e.message);
      return;
    }
    for (const s of (this.data.scholarships || [])) {
      if (s.isAutoKkht) {
        s.historicalCutoffGpa = gpa;
        s.historicalCutoffTp = Math.round(tp);
      }
    }
    this.save();
    this.renderScholarshipScreen();
    this.renderHome();
    alert('Đã cập nhật điểm chuẩn tham khảo kỳ trước và tính lại bảng dự báo KKHT.');
  },

  deleteScholarship(schId) {
    const idx = this.data.scholarships.findIndex(s => s.id === schId);
    if (idx >= 0) {
      this.data.scholarships.splice(idx, 1);
      this.save();
      this.renderScholarshipScreen();
    }
  },

  // =========================================================================
  // MODAL THÊM / SỬA MÔN HỌC
  // =========================================================================
  setPresetWeight(val) {
    document.getElementById('course-weights').value = val;
    this.toggleCustomWeightFields();
  },

  toggleCustomWeightFields() {
    const select = document.getElementById('course-weights');
    const row = document.getElementById('course-custom-weights-row');
    if (!select || !row) return;
    const val = select.value;
    if (val === 'custom') {
      row.style.display = 'grid';
    } else {
      row.style.display = 'none';
      const [m, f] = val.split('-');
      const midInput = document.getElementById('course-custom-mid-weight');
      const finInput = document.getElementById('course-custom-final-weight');
      if (midInput && m) midInput.value = m;
      if (finInput && f) finInput.value = f;
    }
  },

  openAddCourseModal() {
    this.currentEditIndex = -1;
    document.getElementById('modal-course-title').innerText = 'Thêm môn học mới';
    document.getElementById('course-code').value = '';
    document.getElementById('course-name').value = '';
    document.getElementById('course-credits').value = '3';
    document.getElementById('course-weights').value = '30-70';
    this.toggleCustomWeightFields();
    document.getElementById('course-midterm').value = '';
    document.getElementById('course-final').value = '';
    document.getElementById('course-expected-final').value = '';
    document.getElementById('course-gpa-flag').checked = true;
    document.getElementById('course-modal').classList.add('active');
  },

  openEditCourse(idx) {
    this.currentEditIndex = idx;
    const c = this.getCurrentSemester().courses[idx];
    document.getElementById('modal-course-title').innerText = 'Chỉnh sửa môn học';
    document.getElementById('course-code').value = c.code;
    document.getElementById('course-name').value = c.name;
    document.getElementById('course-credits').value = c.credits;
    const weightKey = `${c.midtermWeight}-${c.finalWeight}`;
    const isPreset = ['30-70', '40-60', '50-50'].includes(weightKey);
    document.getElementById('course-weights').value = isPreset ? weightKey : 'custom';
    const midInput = document.getElementById('course-custom-mid-weight');
    const finInput = document.getElementById('course-custom-final-weight');
    if (midInput) midInput.value = c.midtermWeight;
    if (finInput) finInput.value = c.finalWeight;
    this.toggleCustomWeightFields();
    document.getElementById('course-midterm').value = c.midtermGrade !== null ? c.midtermGrade : '';
    document.getElementById('course-final').value = c.finalGrade !== null ? c.finalGrade : '';
    document.getElementById('course-expected-final').value = c.expectedFinalGrade !== null && c.expectedFinalGrade !== undefined ? c.expectedFinalGrade : '';
    document.getElementById('course-gpa-flag').checked = c.countInGpa;
    document.getElementById('course-modal').classList.add('active');
  },

  closeCourseModal() {
    document.getElementById('course-modal').classList.remove('active');
  },

  saveCourseForm() {
    try {
      const code = document.getElementById('course-code').value.trim();
      const name = document.getElementById('course-name').value.trim();
      const credits = Number(document.getElementById('course-credits').value);
      const selectedWeight = document.getElementById('course-weights').value;
      let midW, finW;
      if (selectedWeight === 'custom') {
        midW = Number(document.getElementById('course-custom-mid-weight').value);
        finW = Number(document.getElementById('course-custom-final-weight').value);
      } else {
        const weightVal = selectedWeight.split('-');
        midW = Number(weightVal[0]);
        finW = Number(weightVal[1]);
      }

      if (!code || !name) throw new Error('Mã học phần và tên môn học không được để trống.');
      CalculationService.validateCredits(credits);
      CalculationService.validateWeights(midW, finW);

      const midStr = document.getElementById('course-midterm').value.trim();
      const midGrade = midStr ? Number(midStr) : null;
      if (midGrade !== null) CalculationService.validateScore(midGrade, 'Điểm quá trình');

      const finStr = document.getElementById('course-final').value.trim();
      const finGrade = finStr ? Number(finStr) : null;
      if (finGrade !== null) CalculationService.validateScore(finGrade, 'Điểm cuối kỳ');

      const expStr = document.getElementById('course-expected-final').value.trim();
      const expGrade = expStr ? Number(expStr) : null;
      if (expGrade !== null) CalculationService.validateScore(expGrade, 'Điểm dự kiến');

      const countInGpa = document.getElementById('course-gpa-flag').checked;

      const sem = this.getCurrentSemester();
      if (this.currentEditIndex >= 0) {
        const c = sem.courses[this.currentEditIndex];
        c.code = code;
        c.name = name;
        c.credits = credits;
        c.midtermWeight = midW;
        c.finalWeight = finW;
        c.midtermGrade = midGrade;
        c.finalGrade = finGrade;
        c.expectedFinalGrade = expGrade;
        c.countInGpa = countInGpa;
      } else {
        sem.courses.push({
          code, name, credits,
          midtermWeight: midW,
          finalWeight: finW,
          midtermGrade: midGrade,
          finalGrade: finGrade,
          expectedFinalGrade: expGrade,
          countInGpa,
          chapters: [],
          homeworks: []
        });
      }

      this.save();
      this.closeCourseModal();
      this.renderGpaScreen();
      this.renderHome();
    } catch (e) {
      alert(e.message);
    }
  },

  deleteCourse(idx) {
    const sem = this.getCurrentSemester();
    if (confirm(`Bạn có chắc muốn xóa môn "${sem.courses[idx].name}"?`)) {
      sem.courses.splice(idx, 1);
      this.save();
      this.renderGpaScreen();
      this.renderHome();
    }
  },

  setupGlobalEvents() {
    document.getElementById('gpa-semester-select')?.addEventListener('change', (e) => {
      this.data.currentSemesterId = e.target.value;
      this.save();
      this.renderGpaScreen();
      this.renderHome();
    });

    document.getElementById('home-semester-select')?.addEventListener('change', (e) => {
      this.data.currentSemesterId = e.target.value;
      this.save();
      this.renderHome();
    });

    document.getElementById('gpa-search-input')?.addEventListener('input', () => this.renderGpaScreen());
    document.getElementById('prog-search-input')?.addEventListener('input', () => this.renderProgressScreen());
    document.getElementById('prog-filter-select')?.addEventListener('change', () => this.renderProgressScreen());
    document.getElementById('tp-activity-filter')?.addEventListener('change', () => this.renderTrainingScreen());
    document.getElementById('tp-activity-search')?.addEventListener('input', () => this.renderTrainingScreen());
    const groupFilter = document.getElementById('tp-group-filter');
    if (groupFilter) {
      groupFilter.innerHTML = '<option value="ALL">Mọi nhóm</option>' + RegulationsConfig.CRITERIA_GROUPS
        .map(g => `<option value="${g.id}">${this.escapeHtml(g.name)}</option>`).join('');
      groupFilter.addEventListener('change', () => this.renderTrainingScreen());
    }

    document.getElementById('sch-tp-strategy-select')?.addEventListener('change', (e) => {
      this.data.trainingPointStrategy = e.target.value;
      this.save();
      this.renderScholarshipScreen();
      this.renderHome();
    });

    document.getElementById('course-weights')?.addEventListener('change', () => {
      this.toggleCustomWeightFields();
    });
  }
};
