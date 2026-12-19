/**
 * LỚP CẤU HÌNH QUY CHẾ DUY NHẤT CỦA HOBO TRACKING (MOBILE PWA)
 * Toàn bộ quy chế, thang điểm, ngưỡng loại A/B/C và 5 nhóm điểm rèn luyện
 * đều được tập trung tại đây và ghi rõ "(giả định)" theo yêu cầu đề bài.
 */
const RegulationsConfig = {
  // 1. Thang điểm quy đổi (thang 10 -> điểm chữ -> thang 4.0)
  GRADE_CONVERSION_TABLE: [
    { letter: 'A+', min: 9.5, max: 10.0, gpa4: 4.0 },
    { letter: 'A',  min: 8.5, max: 9.49, gpa4: 4.0 },
    { letter: 'B+', min: 8.0, max: 8.49, gpa4: 3.5 },
    { letter: 'B',  min: 7.0, max: 7.99, gpa4: 3.0 },
    { letter: 'C+', min: 6.5, max: 6.99, gpa4: 2.5 },
    { letter: 'C',  min: 5.5, max: 6.49, gpa4: 2.0 },
    { letter: 'D+', min: 5.0, max: 5.49, gpa4: 1.5 },
    { letter: 'D',  min: 4.0, max: 4.99, gpa4: 1.0 },
    { letter: 'F',  min: 0.0, max: 3.99, gpa4: 0.0 }
  ],

  // 2. Ngưỡng học bổng KKHT (giả định)
  SCHOLARSHIP_THRESHOLDS: {
    A: { level: 'A', name: 'Loại A (Xuất sắc - giả định)', minGpa: 3.60, minTp: 90, benchGpa: 3.75, benchTp: 92 },
    B: { level: 'B', name: 'Loại B (Giỏi - giả định)',     minGpa: 3.20, minTp: 80, benchGpa: 3.40, benchTp: 85 },
    C: { level: 'C', name: 'Loại C (Khá - giả định)',     minGpa: 2.50, minTp: 70, benchGpa: 2.80, benchTp: 75 }
  },

  // 3. Cơ chế lấy điểm rèn luyện xét học bổng
  TP_STRATEGIES: {
    LOWER_OF_TWO: 'Thấp hơn của 2 kỳ (Mặc định - giả định)',
    AVERAGE: 'Trung bình cộng 2 kỳ (giả định)',
    CURRENT: 'Chỉ lấy kỳ này (giả định)'
  },
  DEFAULT_TP_STRATEGY: 'LOWER_OF_TWO',
  // Tên tương ứng trong file sao lưu của bản desktop (enum TrainingPointStrategy)
  DESKTOP_TP_STRATEGIES: {
    LOWER_OF_TWO_SEMESTERS: 'LOWER_OF_TWO',
    AVERAGE_OF_TWO_SEMESTERS: 'AVERAGE',
    CURRENT_SEMESTER_ONLY: 'CURRENT'
  },

  // 4. 5 Nhóm điểm rèn luyện (giả định tối đa 100đ)
  CRITERIA_GROUPS: [
    { id: 1, name: 'Điểm học tập', max: 20, desc: 'Ý thức học tập, nghiên cứu khoa học (tối đa 20đ - giả định)' },
    { id: 2, name: 'Tổ chức kỷ luật', max: 25, desc: 'Ý thức chấp hành nội quy trường lớp (tối đa 25đ - giả định)' },
    { id: 3, name: 'HĐ Chính trị - XH', max: 20, desc: 'Tham gia hoạt động Đoàn - Hội, xã hội (tối đa 20đ - giả định)' },
    { id: 4, name: 'Ý thức công dân', max: 20, desc: 'Phẩm chất công dân và quan hệ cộng đồng (tối đa 20đ - giả định)' },
    { id: 5, name: 'Văn hóa - thể thao', max: 15, desc: 'Kỹ năng mềm, văn nghệ, thể thao (tối đa 15đ - giả định)' }
  ],

  // Ràng buộc nhập liệu
  MIN_GRADE: 0.0,
  MAX_GRADE: 10.0,
  MIN_CREDITS: 1,
  TOTAL_WEIGHT_PERCENT: 100.0
};
