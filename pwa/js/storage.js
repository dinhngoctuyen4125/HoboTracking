/**
 * Storage Service lưu trữ dữ liệu offline vào LocalStorage của điện thoại
 */
const StorageService = {
  KEY: 'hobo_tracking_pwa_data',
  CORRUPTED_KEY: 'hobo_tracking_pwa_data_corrupted',

  // Nội dung gốc của dữ liệu không đọc được ở lần loadData gần nhất (null nếu đọc bình thường)
  corruptedRaw: null,

  loadData() {
    this.corruptedRaw = null;
    let json = null;
    try {
      json = localStorage.getItem(this.KEY);
      if (json) {
        return this.normalizeData(JSON.parse(json));
      }
    } catch (e) {
      console.warn('Lỗi khi đọc LocalStorage:', e);
      if (json) this.keepCorruptedData(json);
    }
    return this.createSampleData();
  },

  createSampleData() {
    return JSON.parse(JSON.stringify(DEFAULT_SAMPLE_DATA));
  },

  // Lần lưu kế tiếp sẽ ghi đè lên KEY, nên phải cất bản gốc sang chỗ khác trước
  keepCorruptedData(json) {
    this.corruptedRaw = json;
    try {
      localStorage.setItem(this.CORRUPTED_KEY, json);
    } catch (e) {
      console.error('Không cất được bản gốc của dữ liệu hỏng:', e);
    }
  },

  hasSemesters(data) {
    return Array.isArray(data?.semesters) && data.semesters.length > 0;
  },

  /**
   * Đưa dữ liệu về đúng dạng PWA dùng. File sao lưu của bản desktop bỏ hẳn các trường null
   * và đặt tên cơ chế lấy ĐRL khác, nên phải bù lại trước khi tính toán.
   */
  normalizeData(data) {
    if (!this.hasSemesters(data)) {
      throw new Error('Dữ liệu không chứa học kỳ nào.');
    }

    const strategy = RegulationsConfig.DESKTOP_TP_STRATEGIES[data.trainingPointStrategy] ?? data.trainingPointStrategy;
    data.trainingPointStrategy = Object.keys(RegulationsConfig.TP_STRATEGIES).includes(strategy)
      ? strategy
      : RegulationsConfig.DEFAULT_TP_STRATEGY;

    data.semesters.forEach(sem => this.normalizeSemester(sem));
    if (!Array.isArray(data.scholarships)) data.scholarships = [];
    return data;
  },

  // Điền giá trị mặc định cho các trường còn thiếu của một học kỳ
  normalizeSemester(sem) {
    sem.name ??= `Kỳ ${sem.id}`;
    sem.trainingPointCurrent ??= 0;
    sem.trainingPointPrevious ??= 0;
    sem.targetTrainingPoint ??= 90;
    sem.courses ??= [];
    sem.activities ??= [];
    sem.notifications ??= [];
    for (const c of sem.courses) {
      c.midtermGrade ??= null;
      c.finalGrade ??= null;
      c.expectedFinalGrade ??= null;
      c.chapters ??= [];
      c.homeworks ??= [];
    }
    return sem;
  },

  saveData(data) {
    try {
      localStorage.setItem(this.KEY, JSON.stringify(data));
      return true;
    } catch (e) {
      console.error('Lỗi khi ghi LocalStorage:', e);
      return false;
    }
  }
};
