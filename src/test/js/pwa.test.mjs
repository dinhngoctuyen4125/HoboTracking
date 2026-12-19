// Test logic của bản PWA, chạy bằng: node --test src/test/js/pwa.test.mjs
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { join, relative, sep } from 'node:path';
import { fileURLToPath } from 'node:url';
import vm from 'node:vm';

const jsDir = new URL('../../../pwa/js/', import.meta.url);

// Các file PWA là script thường (không phải module) nên nạp chung vào một context với DOM giả
function loadApp(stored = {}) {
  const store = new Map(Object.entries(stored));
  const alerts = [];
  const context = {
    console: { ...console, warn() {}, error() {} },
    store,
    alerts,
    storageFull: false,
    alert: (msg) => alerts.push(msg),
    confirm: (msg) => { alerts.push(msg); return false; },
    localStorage: {
      getItem: (k) => store.get(k) ?? null,
      setItem: (k, v) => {
        if (context.storageFull) throw new Error('QuotaExceededError');
        store.set(k, v);
      },
      removeItem: (k) => store.delete(k)
    },
    document: {
      getElementById: () => ({ style: {}, value: '', addEventListener() {} })
    }
  };
  const source = ['config', 'model', 'calculation', 'storage', 'controller']
    .map((name) => readFileSync(new URL(`${name}.js`, jsDir), 'utf8'))
    .join('\n');
  vm.runInNewContext(`${source}
    this.AppController = AppController;
    this.CalculationService = CalculationService;
    this.ProbabilityEstimator = ProbabilityEstimator;
    this.NotificationService = NotificationService;`, context);
  context.AppController.init();
  return context;
}

function setup(points) {
  const { AppController: app } = loadApp();
  const sem = app.getCurrentSemester();
  sem.trainingPointCurrent = points;
  return { app, sem, act: sem.activities.find((a) => a.id === 'act2') }; // act2: +4 điểm, chưa tham gia
}

test('điểm bị chặn ở 100 thì khi hủy chỉ trừ phần đã thực cộng', () => {
  const { app, sem } = setup(98);
  app.markActivityParticipated('act2');
  assert.equal(sem.trainingPointCurrent, 100);
  app.toggleActivityStatus('act2');
  assert.equal(sem.trainingPointCurrent, 98);
});

test('hoạt động trùng tiêu chí không bị trừ điểm khi hủy hoặc xóa', () => {
  const { app, sem, act } = setup(80);
  act.criterionSubCode = sem.activities.find((a) => a.participated).criterionSubCode;
  app.markActivityParticipated('act2');
  assert.equal(act.participated, true);
  app.toggleActivityStatus('act2');
  assert.equal(sem.trainingPointCurrent, 80);

  app.markActivityParticipated('act2');
  app.deleteActivity('act2');
  assert.equal(sem.trainingPointCurrent, 80);
});

test('dữ liệu cũ chưa có creditedPoints thì trừ đủ điểm của hoạt động', () => {
  const { app, sem } = setup(89);
  app.deleteActivity('act1'); // +3 điểm, đã tham gia
  assert.equal(sem.trainingPointCurrent, 86);
});

test('kết luận nêu loại cao nhất mà sinh viên có khả năng đạt', () => {
  const { ProbabilityEstimator: estimator } = loadApp();
  const conclusion = (gpa, tp) => estimator.evaluateKkht(gpa, tp, tp, 'LOWER_OF_TWO', null).conclusionText;
  assert.match(conclusion(4.0, 100), /^Chúc mừng! Khả năng đạt học bổng Loại A/);
  assert.match(conclusion(3.6, 90), /loại B tới .* loại A chỉ khoảng 50%/);
  assert.match(conclusion(3.5, 88), /^Khả năng đạt học bổng Loại B/);
  assert.match(conclusion(3.2, 80), /loại C tới .* loại B chỉ khoảng 50%/);
  assert.match(conclusion(2.5, 70), /^Bạn đang có cơ hội đạt học bổng Loại C/);
  assert.match(conclusion(2.0, 60), /^Hiện tại bạn chưa đủ điều kiện/);
});

test('kịch bản xấu bỏ qua môn chưa có điểm và báo đúng khi vẫn giữ được Loại A', () => {
  const { CalculationService: calc } = loadApp();
  const sem = {
    courses: [
      { code: 'IT1110', name: 'Tin học', credits: 4, midtermWeight: 30, finalWeight: 70, midtermGrade: 9.5, finalGrade: 9.5, expectedFinalGrade: null, countInGpa: true },
      { code: 'CH2012', name: 'TN Hóa', credits: 1, midtermWeight: 50, finalWeight: 50, midtermGrade: 9.0, finalGrade: 9.0, expectedFinalGrade: null, countInGpa: true },
      { code: 'ME2016E', name: 'Vẽ kỹ thuật', credits: 3, midtermWeight: 50, finalWeight: 50, midtermGrade: null, finalGrade: null, expectedFinalGrade: null, countInGpa: true }
    ]
  };
  const res = calc.simulateWorstCase(sem, 'CH2012', 'C');
  assert.equal(res.droppedGpa, 3.6);
  assert.match(res.lostScholarship, /Vẫn đủ ngưỡng học bổng Loại A/);
});

test('tính điểm CK cần đạt bỏ qua môn chưa có ĐQT và chặn trọng số âm / chia cho 0', () => {
  const { CalculationService: calc } = loadApp();
  assert.throws(() => calc.validateWeights(-10, 110));
  assert.throws(() => calc.validateGpa(4.5));

  const sem = {
    courses: [
      { code: 'MI1121', name: 'Giải tích II', credits: 3, midtermWeight: 30, finalWeight: 70, midtermGrade: 10.0, finalGrade: 6.0, countInGpa: true },
      { code: 'ME2016E', name: 'Vẽ kỹ thuật', credits: 3, midtermWeight: 50, finalWeight: 50, midtermGrade: 8.0, finalGrade: null, countInGpa: true },
      { code: 'PH1026', name: 'Vật lý II', credits: 3, midtermWeight: 30, finalWeight: 70, midtermGrade: null, finalGrade: null, countInGpa: true }
    ]
  };
  const req = calc.calculateRequiredFinalExamGrades(sem, 3.5);
  assert.equal(req.ME2016E, 9.0);
  assert.equal(req.PH1026, undefined);

  const zeroFinal = calc.calculateRequiredFinalExamGrades({
    courses: [{ code: 'PE101', name: 'Thực hành', credits: 2, midtermWeight: 100, finalWeight: 0, midtermGrade: 9.0, finalGrade: null, countInGpa: true }]
  }, 3.6);
  assert.equal(zeroFinal.PE101, 0);
});

test('phân bổ 5 nhóm ĐRL không cộng trùng và tổng bằng đúng điểm hiện tại', () => {
  const { CalculationService: calc } = loadApp();
  const groups = calc.calculateCriteriaGroupScores({
    trainingPointCurrent: 89,
    activities: [
      { criteriaGroupId: 5, points: 3, creditedPoints: 3, participated: true },
      { criteriaGroupId: 5, points: 6, creditedPoints: 0, participated: true }
    ]
  });
  const sum = groups.reduce((s, g) => s + g.score, 0);
  assert.equal(sum, 89);
  for (const g of groups) {
    assert.ok(g.score >= 0 && g.score <= g.max);
  }
});

test('escapeHtml ngăn vỡ HTML và daysUntilDue tính theo ngày địa phương', () => {
  const { AppController: app, NotificationService: notif } = loadApp();
  assert.equal(app.escapeHtml(`<script>'x'</script>`), '&lt;script&gt;&#39;x&#39;&lt;/script&gt;');
  const today = new Date(2026, 9, 26, 23, 30, 0); // 2026-10-26 23:30 giờ địa phương
  assert.equal(notif.daysUntilDue('2026-10-26', today), 0);
  assert.equal(notif.daysUntilDue('2026-10-25', today), -1);
  assert.equal(notif.daysUntilDue('2026-10-27', today), 1);
});

test('importJsonText từ chối JSON sai định dạng/trùng mã và giữ nguyên dữ liệu cũ', () => {
  const { AppController: app } = loadApp();
  const beforeId = app.data.currentSemesterId;
  for (const bad of ['', 'not-json', '{}', '{"semesters":[]}', '{"semesters":[{"name":"Thiếu mã"}]}',
    '{"semesters":[{"id":"2025.2","name":"A"},{"id":"2025.2","name":"B"}]}']) {
    assert.throws(() => app.importJsonText(bad));
    assert.equal(app.data.currentSemesterId, beforeId);
  }
  const imported = app.importJsonText(JSON.stringify({
    currentSemesterId: '2026.1',
    semesters: [{ id: '2026.1', name: 'Kỳ 2026.1', trainingPointCurrent: 92, trainingPointPrevious: 88, targetTrainingPoint: 90, courses: [], activities: [], notifications: [] }]
  }));
  assert.equal(imported.currentSemesterId, '2026.1');
  assert.equal(app.getCurrentSemester().trainingPointCurrent, 92);
});

// Bản desktop dùng Gson: bỏ hẳn các trường null khi xuất JSON
const asDesktopBackup = (data) => JSON.stringify(
  { ...data, trainingPointStrategy: 'AVERAGE_OF_TWO_SEMESTERS' },
  (key, value) => (value === null ? undefined : value)
);

test('nhập file sao lưu của bản desktop cho ra đúng GPA, tín chỉ và cơ chế ĐRL', () => {
  const { AppController: app, CalculationService: calc } = loadApp();
  const course = app.getCurrentSemester().courses[0];
  course.midtermGrade = null; // có điểm cuối kỳ nhưng chưa có điểm quá trình
  const summary = () => [
    calc.calculateSemesterGpa(app.getCurrentSemester()),
    calc.calculateCumulativeCpa(app.data.semesters),
    calc.calculateCumulativeCredits(app.data.semesters)
  ];
  const before = summary();

  app.importJsonText(asDesktopBackup(app.data));
  assert.deepEqual(summary(), before);
  assert.equal(app.data.trainingPointStrategy, 'AVERAGE');
  assert.equal(app.getCurrentSemester().courses[0].midtermGrade, null);
});

test('dữ liệu desktop đã lỡ nhập từ trước được sửa lại khi mở ứng dụng', () => {
  const sample = loadApp().AppController.data;
  const { AppController: app, CalculationService: calc } = loadApp({ hobo_tracking_pwa_data: asDesktopBackup(sample) });
  assert.equal(calc.calculateCumulativeCredits(app.data.semesters), 29);
  assert.equal(app.data.trainingPointStrategy, 'AVERAGE');
});

test('dữ liệu lưu bị hỏng thì giữ lại bản gốc và báo cho người dùng', () => {
  for (const raw of ['{"semesters":[{"id":"2025', '{}', 'null']) {
    const { AppController: app, store, alerts } = loadApp({ hobo_tracking_pwa_data: raw });
    assert.equal(store.get('hobo_tracking_pwa_data_corrupted'), raw);
    assert.match(alerts[0], /Dữ liệu đã lưu bị hỏng/);
    assert.ok(app.data.semesters.length > 0);
  }
  assert.equal(loadApp().alerts.length, 0);
});

test('lưu thất bại thì báo một lần, nhập JSON hoặc nạp dữ liệu mẫu thất bại thì giữ dữ liệu cũ', () => {
  const context = loadApp();
  const { AppController: app, alerts } = context;
  context.storageFull = true;
  assert.equal(app.save(), false);
  app.save();
  assert.equal(alerts.length, 1);

  const before = app.data;
  assert.throws(() => app.importJsonText('{"semesters":[{"id":"2026.1"}]}'), /Không lưu được/);
  assert.equal(app.data, before);
  context.confirm = () => true;
  app.resetSampleData();
  assert.match(alerts.pop(), /Không lưu được/);
  assert.equal(app.data, before);

  context.storageFull = false;
  assert.equal(app.save(), true);
  context.storageFull = true;
  app.save();
  assert.equal(alerts.length, 2);
});

test('service worker lưu đủ mọi file trong pwa/ để chạy offline', () => {
  const pwaDir = fileURLToPath(new URL('../', jsDir));
  const notCached = ['sw.js', 'fonts/OFL.txt'];
  const files = readdirSync(pwaDir, { recursive: true, withFileTypes: true })
    .filter((entry) => entry.isFile())
    .map((entry) => relative(pwaDir, join(entry.parentPath, entry.name)).split(sep).join('/'))
    .filter((path) => !notCached.includes(path));
  const assets = vm.runInNewContext(`${readFileSync(join(pwaDir, 'sw.js'), 'utf8')}; ASSETS`, { self: { addEventListener() {} } });
  assert.deepEqual([...assets].sort(), ['./', ...files.map((path) => `./${path}`)].sort());
});

test('hiệu chỉnh điểm chuẩn ngành ảnh hưởng tới xác suất KKHT trong PWA', () => {
  const { ProbabilityEstimator: estimator } = loadApp();
  const base = estimator.evaluateKkht(3.50, 89, 89, 'LOWER_OF_TWO', null, 3.40, 85);
  const stricter = estimator.evaluateKkht(3.50, 89, 89, 'LOWER_OF_TWO', null, 3.70, 92);
  assert.ok(stricter.B.prob < base.B.prob);
});
