/**
 * Dữ liệu mẫu ban đầu nạp sẵn chuẩn xác theo 4 wireframe vẽ tay
 */
const DEFAULT_SAMPLE_DATA = {
  currentSemesterId: '2025.2',
  trainingPointStrategy: 'LOWER_OF_TWO',
  semesters: [
    {
      id: "2023.1",
      name: "Kỳ 2023.1",
      trainingPointCurrent: 78,
      trainingPointPrevious: 0,
      targetTrainingPoint: 90,
      courses: [
        {"code": "SSH1111", "name": "Triết học Mác - Lênin", "credits": 3, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 7.5, "finalGrade": 7.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20231_0a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 75}, {"id": "s20231_0b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 70}], "homeworks": [{"id": "hw_s20231_0", "title": "Bài tập tổng hợp Triết học Mác - Lênin", "dueDate": "2024-01-05", "completed": true}]},
        {"code": "EM1170", "name": "Pháp luật đại cương", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20231_1a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20231_1b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20231_1", "title": "Bài tập tổng hợp Pháp luật đại cương", "dueDate": "2024-01-05", "completed": true}]},
        {"code": "CH1018", "name": "Hóa học đại cương", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 7.0, "finalGrade": 6.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20231_2a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 70}, {"id": "s20231_2b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 65}], "homeworks": [{"id": "hw_s20231_2", "title": "Bài tập tổng hợp Hóa học đại cương", "dueDate": "2024-01-05", "completed": true}]},
        {"code": "FL1100", "name": "Tiếng Anh chuyên ngành I", "credits": 3, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20231_3a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20231_3b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20231_3", "title": "Bài tập tổng hợp Tiếng Anh chuyên ngành I", "dueDate": "2024-01-05", "completed": true}]},
        {"code": "IT1014", "name": "Nhập môn công nghệ số", "credits": 2, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 9.0, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20231_4a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20231_4b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20231_4", "title": "Bài tập tổng hợp Nhập môn công nghệ số", "dueDate": "2024-01-05", "completed": true}]},
        {"code": "CH2000", "name": "Nhập môn Kỹ thuật Hóa học", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.5, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20231_5a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20231_5b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20231_5", "title": "Bài tập tổng hợp Nhập môn Kỹ thuật Hóa học", "dueDate": "2024-01-05", "completed": true}]},
        {"code": "PE1014", "name": "Lý luận thể dục thể thao", "credits": 1, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": false, "chapters": [{"id": "s20231_6a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20231_6b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20231_6", "title": "Bài tập tổng hợp Lý luận thể dục thể thao", "dueDate": "2024-01-05", "completed": true}]},
      ],
      activities: [
        {"id": "act101", "name": "Tuần sinh hoạt công dân đầu khóa", "points": 4, "criteriaGroupId": 4, "criterionSubCode": "C4_DEMO101", "date": "2023-09-12", "participated": true, "estimatedHours": 6, "description": "Dữ liệu minh họa"},
        {"id": "act102", "name": "Cuộc thi tìm hiểu quy chế đào tạo", "points": 3, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO102", "date": "2023-10-05", "participated": true, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act103", "name": "Giải bóng đá tân sinh viên", "points": 3, "criteriaGroupId": 5, "criterionSubCode": "C5_DEMO103", "date": "2023-11-19", "participated": true, "estimatedHours": 4, "description": "Dữ liệu minh họa"},
      ],
      notifications: []
    },
    {
      id: "2023.2",
      name: "Kỳ 2023.2",
      trainingPointCurrent: 80,
      trainingPointPrevious: 78,
      targetTrainingPoint: 90,
      courses: [
        {"code": "SSH1121", "name": "Kinh tế chính trị Mác - Lênin", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20232_0a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20232_0b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20232_0", "title": "Bài tập tổng hợp Kinh tế chính trị Mác - Lênin", "dueDate": "2024-06-10", "completed": true}]},
        {"code": "FL1101", "name": "Tiếng Anh chuyên ngành II", "credits": 3, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.5, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20232_1a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20232_1b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20232_1", "title": "Bài tập tổng hợp Tiếng Anh chuyên ngành II", "dueDate": "2024-06-10", "completed": true}]},
        {"code": "ME2015", "name": "Đồ họa kỹ thuật cơ bản", "credits": 3, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 7.5, "finalGrade": 7.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20232_2a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 75}, {"id": "s20232_2b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 70}], "homeworks": [{"id": "hw_s20232_2", "title": "Bài tập tổng hợp Đồ họa kỹ thuật cơ bản", "dueDate": "2024-06-10", "completed": true}]},
        {"code": "MI2020", "name": "Xác suất thống kê", "credits": 3, "midtermWeight": 30, "finalWeight": 70, "midtermGrade": 8.0, "finalGrade": 6.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20232_3a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20232_3b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 65}], "homeworks": [{"id": "hw_s20232_3", "title": "Bài tập tổng hợp Xác suất thống kê", "dueDate": "2024-06-10", "completed": true}]},
        {"code": "CH3051", "name": "Hóa vô cơ", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 8.5, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20232_4a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20232_4b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20232_4", "title": "Bài tập tổng hợp Hóa vô cơ", "dueDate": "2024-06-10", "completed": true}]},
        {"code": "EE2012", "name": "Kỹ thuật điện", "credits": 2, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 7.0, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20232_5a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 70}, {"id": "s20232_5b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20232_5", "title": "Bài tập tổng hợp Kỹ thuật điện", "dueDate": "2024-06-10", "completed": true}]},
        {"code": "PE2102", "name": "Bóng chuyền", "credits": 1, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 9.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": false, "chapters": [{"id": "s20232_6a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20232_6b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20232_6", "title": "Bài tập tổng hợp Bóng chuyền", "dueDate": "2024-06-10", "completed": true}]},
      ],
      activities: [
        {"id": "act111", "name": "Chiến dịch Xuân tình nguyện", "points": 5, "criteriaGroupId": 3, "criterionSubCode": "C3_DEMO111", "date": "2024-02-18", "participated": true, "estimatedHours": 8, "description": "Dữ liệu minh họa"},
        {"id": "act112", "name": "Hiến máu nhân đạo", "points": 4, "criteriaGroupId": 4, "criterionSubCode": "C4_DEMO112", "date": "2024-03-24", "participated": true, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act113", "name": "Hội thi Olympic Toán học sinh viên", "points": 4, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO113", "date": "2024-04-14", "participated": true, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
      ],
      notifications: []
    },
    {
      id: "2024.1",
      name: "Kỳ 2024.1",
      trainingPointCurrent: 82,
      trainingPointPrevious: 80,
      targetTrainingPoint: 90,
      courses: [
        {"code": "SSH1131", "name": "Chủ nghĩa xã hội khoa học", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.5, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20241_0a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20241_0b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20241_0", "title": "Bài tập tổng hợp Chủ nghĩa xã hội khoa học", "dueDate": "2025-01-08", "completed": true}]},
        {"code": "MI1131", "name": "Giải tích III", "credits": 3, "midtermWeight": 30, "finalWeight": 70, "midtermGrade": 9.0, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20241_1a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20241_1b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20241_1", "title": "Bài tập tổng hợp Giải tích III", "dueDate": "2025-01-08", "completed": true}]},
        {"code": "CH3061", "name": "Hóa lý I", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 8.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20241_2a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20241_2b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20241_2", "title": "Bài tập tổng hợp Hóa lý I", "dueDate": "2025-01-08", "completed": true}]},
        {"code": "CH3220", "name": "Hóa phân tích định lượng", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 8.5, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20241_3a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20241_3b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20241_3", "title": "Bài tập tổng hợp Hóa phân tích định lượng", "dueDate": "2025-01-08", "completed": true}]},
        {"code": "CH3081", "name": "Thí nghiệm Hóa lý", "credits": 1, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 9.0, "finalGrade": 9.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20241_4a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20241_4b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 90}], "homeworks": [{"id": "hw_s20241_4", "title": "Bài tập tổng hợp Thí nghiệm Hóa lý", "dueDate": "2025-01-08", "completed": true}]},
        {"code": "EM1010", "name": "Quản trị học đại cương", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20241_5a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20241_5b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20241_5", "title": "Bài tập tổng hợp Quản trị học đại cương", "dueDate": "2025-01-08", "completed": true}]},
        {"code": "PE2202", "name": "Bơi lội", "credits": 1, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": false, "chapters": [{"id": "s20241_6a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20241_6b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20241_6", "title": "Bài tập tổng hợp Bơi lội", "dueDate": "2025-01-08", "completed": true}]},
      ],
      activities: [
        {"id": "act121", "name": "Tiếp sức mùa thi", "points": 5, "criteriaGroupId": 3, "criterionSubCode": "C3_DEMO121", "date": "2024-09-08", "participated": true, "estimatedHours": 8, "description": "Dữ liệu minh họa"},
        {"id": "act122", "name": "Hội diễn văn nghệ chào mừng 15/10", "points": 3, "criteriaGroupId": 5, "criterionSubCode": "C5_DEMO122", "date": "2024-10-12", "participated": true, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
        {"id": "act123", "name": "Sinh hoạt lớp và đánh giá rèn luyện", "points": 2, "criteriaGroupId": 2, "criterionSubCode": "C2_DEMO123", "date": "2024-12-20", "participated": true, "estimatedHours": 1, "description": "Dữ liệu minh họa"},
      ],
      notifications: []
    },
    {
      id: '2024.2',
      name: 'Kỳ 2024.2',
      trainingPointCurrent: 85,
      trainingPointPrevious: 82,
      targetTrainingPoint: 90,
      courses: [
        { code: 'MI1111', name: 'Giải tích I', credits: 4, midtermWeight: 30, finalWeight: 70, midtermGrade: 9.0, finalGrade: 8.0, expectedFinalGrade: null, countInGpa: true, chapters: [], homeworks: [] },
        { code: 'MI1141', name: 'Đại số', credits: 3, midtermWeight: 30, finalWeight: 70, midtermGrade: 8.5, finalGrade: 8.5, expectedFinalGrade: null, countInGpa: true, chapters: [], homeworks: [] },
        {"code": "SSH1141", "name": "Lịch sử Đảng Cộng sản Việt Nam", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20242_0a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20242_0b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20242_0", "title": "Bài tập tổng hợp Lịch sử Đảng Cộng sản Việt Nam", "dueDate": "2025-06-12", "completed": true}]},
        {"code": "CH3062", "name": "Hóa lý II", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 8.5, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20242_1a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20242_1b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20242_1", "title": "Bài tập tổng hợp Hóa lý II", "dueDate": "2025-06-12", "completed": true}]},
        {"code": "CH3400", "name": "Quá trình và thiết bị truyền nhiệt", "credits": 3, "midtermWeight": 30, "finalWeight": 70, "midtermGrade": 8.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20242_2a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20242_2b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20242_2", "title": "Bài tập tổng hợp Quá trình và thiết bị truyền nhiệt", "dueDate": "2025-06-12", "completed": true}]},
        {"code": "MI1151", "name": "Phương pháp tính", "credits": 2, "midtermWeight": 30, "finalWeight": 70, "midtermGrade": 9.0, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20242_3a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20242_3b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20242_3", "title": "Bài tập tổng hợp Phương pháp tính", "dueDate": "2025-06-12", "completed": true}]},
        {"code": "CH4010", "name": "An toàn trong công nghiệp hóa chất", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 9.0, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20242_4a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20242_4b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20242_4", "title": "Bài tập tổng hợp An toàn trong công nghiệp hóa chất", "dueDate": "2025-06-12", "completed": true}]},
      ],
      activities: [
        {"id": "act141", "name": "Hội thảo kỹ năng viết CV", "points": 3, "criteriaGroupId": 5, "criterionSubCode": "C5_DEMO141", "date": "2025-03-15", "participated": true, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act142", "name": "Chủ nhật xanh Bách khoa", "points": 4, "criteriaGroupId": 3, "criterionSubCode": "C3_DEMO142", "date": "2025-04-06", "participated": true, "estimatedHours": 4, "description": "Dữ liệu minh họa"},
        {"id": "act143", "name": "Cuộc thi sáng tạo trẻ", "points": 4, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO143", "date": "2025-05-10", "participated": true, "estimatedHours": 6, "description": "Dữ liệu minh họa"},
      ],
      notifications: []
    },
    {
      id: "2025.1",
      name: "Kỳ 2025.1",
      trainingPointCurrent: 85,
      trainingPointPrevious: 85,
      targetTrainingPoint: 90,
      courses: [
        {"code": "SSH1151", "name": "Tư tưởng Hồ Chí Minh", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 9.0, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_0a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20251_0b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20251_0", "title": "Bài tập tổng hợp Tư tưởng Hồ Chí Minh", "dueDate": "2026-01-09", "completed": true}]},
        {"code": "CH3420", "name": "Quá trình và thiết bị chuyển khối", "credits": 3, "midtermWeight": 30, "finalWeight": 70, "midtermGrade": 9.0, "finalGrade": 8.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_1a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20251_1b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 80}], "homeworks": [{"id": "hw_s20251_1", "title": "Bài tập tổng hợp Quá trình và thiết bị chuyển khối", "dueDate": "2026-01-09", "completed": true}]},
        {"code": "CH3300", "name": "Công nghệ hóa học đại cương", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 8.5, "finalGrade": 8.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_2a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 85}, {"id": "s20251_2b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 85}], "homeworks": [{"id": "hw_s20251_2", "title": "Bài tập tổng hợp Công nghệ hóa học đại cương", "dueDate": "2026-01-09", "completed": true}]},
        {"code": "CH4080", "name": "Hóa học polyme", "credits": 3, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 9.0, "finalGrade": 9.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_3a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20251_3b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 90}], "homeworks": [{"id": "hw_s20251_3", "title": "Bài tập tổng hợp Hóa học polyme", "dueDate": "2026-01-09", "completed": true}]},
        {"code": "CH3452", "name": "Mô phỏng trong công nghệ hóa học", "credits": 2, "midtermWeight": 40, "finalWeight": 60, "midtermGrade": 9.5, "finalGrade": 9.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_4a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 95}, {"id": "s20251_4b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 90}], "homeworks": [{"id": "hw_s20251_4", "title": "Bài tập tổng hợp Mô phỏng trong công nghệ hóa học", "dueDate": "2026-01-09", "completed": true}]},
        {"code": "FL2024", "name": "Tiếng Nhật cơ sở", "credits": 3, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 8.0, "finalGrade": 7.5, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_5a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 80}, {"id": "s20251_5b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 75}], "homeworks": [{"id": "hw_s20251_5", "title": "Bài tập tổng hợp Tiếng Nhật cơ sở", "dueDate": "2026-01-09", "completed": true}]},
        {"code": "CH3456", "name": "Đồ án quá trình và thiết bị", "credits": 2, "midtermWeight": 50, "finalWeight": 50, "midtermGrade": 9.0, "finalGrade": 9.0, "expectedFinalGrade": null, "countInGpa": true, "chapters": [{"id": "s20251_6a", "name": "Chương I: Kiến thức nền tảng", "understandingLevel": 90}, {"id": "s20251_6b", "name": "Chương II: Vận dụng và bài tập", "understandingLevel": 90}], "homeworks": [{"id": "hw_s20251_6", "title": "Bài tập tổng hợp Đồ án quá trình và thiết bị", "dueDate": "2026-01-09", "completed": true}]},
      ],
      activities: [
        {"id": "act131", "name": "Ngày hội việc làm Bách khoa", "points": 3, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO131", "date": "2025-10-18", "participated": true, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
        {"id": "act132", "name": "Mùa hè xanh tổng kết", "points": 5, "criteriaGroupId": 3, "criterionSubCode": "C3_DEMO132", "date": "2025-09-20", "participated": true, "estimatedHours": 6, "description": "Dữ liệu minh họa"},
        {"id": "act133", "name": "Giải chạy gây quỹ học bổng", "points": 3, "criteriaGroupId": 5, "criterionSubCode": "C5_DEMO133", "date": "2025-11-30", "participated": true, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act134", "name": "Tổng vệ sinh ký túc xá", "points": 2, "criteriaGroupId": 4, "criterionSubCode": "C4_DEMO134", "date": "2025-12-14", "participated": true, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
      ],
      notifications: []
    },
    {
      id: '2025.2',
      name: 'Kỳ 2025.2',
      trainingPointCurrent: 89,
      trainingPointPrevious: 85,
      targetTrainingPoint: 90,
      courses: [
        {
          code: 'MI1121',
          name: 'Giải tích II',
          credits: 3,
          midtermWeight: 30,
          finalWeight: 70,
          midtermGrade: 10.0,
          finalGrade: 6.0,
          expectedFinalGrade: null,
          countInGpa: true,
          chapters: [
            { id: 'c1', name: 'Chương I: Hàm nhiều biến & Đạo hàm riêng', understandingLevel: 85 },
            { id: 'c2', name: 'Chương II: Tích phân bội', understandingLevel: 70 }
          ],
          homeworks: [
            { id: 'hw1', title: 'Bài tập tích phân 2 lớp', dueDate: '2026-10-30', completed: true },
            {"id": "hw8", "title": "Bài tập chuỗi và phương trình vi phân", "dueDate": "2027-01-05", "completed": false}
          ]
        },
        {
          code: 'PH1110',
          name: 'Vật Lý Đại cương I',
          credits: 3,
          midtermWeight: 30,
          finalWeight: 70,
          midtermGrade: 10.0,
          finalGrade: 7.5,
          expectedFinalGrade: null,
          countInGpa: true,
          chapters: [
            { id: 'c3', name: 'Chương I: Động học & Động lực học chất điểm', understandingLevel: 90 }
          ],
          homeworks: [
            { id: 'hw2', title: 'Báo cáo thí nghiệm con lắc', dueDate: '2026-10-26', completed: true }
          ]
        },
        {
          code: 'CH2011',
          name: 'Hoá hữu cơ',
          credits: 3,
          midtermWeight: 40,
          finalWeight: 60,
          midtermGrade: 9.5,
          finalGrade: 9.0,
          expectedFinalGrade: null,
          countInGpa: true,
          chapters: [
            { id: 'c4', name: 'Chương I: Cấu trúc hợp chất hữu cơ', understandingLevel: 95 }
          ],
          homeworks: [
            {"id": "hw9", "title": "Tiểu luận cơ chế phản ứng hữu cơ", "dueDate": "2027-01-12", "completed": false}
          ]
        },
        {
          code: 'CH2012',
          name: 'TN hoá hữu cơ',
          credits: 1,
          midtermWeight: 50,
          finalWeight: 50,
          midtermGrade: 9.0,
          finalGrade: 9.0,
          expectedFinalGrade: null,
          countInGpa: true,
          chapters: [],
          homeworks: []
        },
        {
          code: 'IT1110',
          name: 'Tin học đại cương',
          credits: 4,
          midtermWeight: 30,
          finalWeight: 70,
          midtermGrade: 10.0,
          finalGrade: 8.8,
          expectedFinalGrade: null,
          countInGpa: true,
          chapters: [
            { id: 'c5', name: 'Chương I: Lập trình C cơ bản', understandingLevel: 95 },
            { id: 'c6', name: 'Chương II: Mảng & Con trỏ', understandingLevel: 88 }
          ],
          homeworks: [
            { id: 'hw3', title: 'Bài tập mảng 2 chiều', dueDate: '2026-10-28', completed: true }
          ]
        },
        {
          code: 'ME2016E',
          name: 'Vẽ kỹ thuật',
          credits: 3,
          midtermWeight: 50,
          finalWeight: 50,
          midtermGrade: 9.0,
          finalGrade: null,
          expectedFinalGrade: 8.5,
          countInGpa: true,
          chapters: [
            { id: 'c7', name: 'Chương I: Tiêu chuẩn bản vẽ kỹ thuật', understandingLevel: 75 },
            { id: 'c8', name: 'Chương II: Hình chiếu thẳng góc', understandingLevel: 40 }
          ],
          homeworks: [
            { id: 'hw4', title: 'Hoàn thành SBT 3.4.2', dueDate: '2026-10-26', completed: true },
            {"id": "hw10", "title": "Bản vẽ lắp cụm chi tiết", "dueDate": "2027-01-08", "completed": false}
          ]
        },
        {
          code: 'PH1026',
          name: 'Vật lý đại cương II',
          credits: 3,
          midtermWeight: 30,
          finalWeight: 70,
          midtermGrade: 9.0,
          finalGrade: null,
          expectedFinalGrade: 8.0,
          countInGpa: true,
          chapters: [
            { id: 'c9', name: 'Chương I: Điện trường tĩnh & Điện thế', understandingLevel: 80 },
            { id: 'c10', name: 'Chương II: Từ trường & Cảm ứng điện từ', understandingLevel: 50 }
          ],
          homeworks: [
            { id: 'hw5', title: 'Hoàn thành báo cáo TN', dueDate: '2026-10-25', completed: true },
            { id: 'hw6', title: 'Làm Assignment 22.34,...', dueDate: '2026-12-22', completed: false }
          ]
        },
        {
          code: 'CH3028E',
          name: 'Hoá phân tích',
          credits: 2,
          midtermWeight: 40,
          finalWeight: 60,
          midtermGrade: 8.5,
          finalGrade: null,
          expectedFinalGrade: 8.0,
          countInGpa: true,
          chapters: [
            { id: 'c11', name: 'Chương I: Cân bằng hoá học', understandingLevel: 65 }
          ],
          homeworks: [
            { id: 'hw7', title: 'Tính nồng độ dung dịch chuẩn', dueDate: '2026-12-28', completed: false }
          ]
        }
      ],
      activities: [
        {
          id: 'act1',
          name: 'Tham gia hội thảo tăng cường kĩ năng mềm - SESIKO JOBFAIR - NGÀY HỘI HƯỚNG NGHIỆP',
          points: 3,
          criteriaGroupId: 5,
          criterionSubCode: 'C5_JOBFAIR',
          date: '2026-04-10',
          participated: true,
          estimatedHours: 3,
          description: 'Hội thảo hướng nghiệp & phỏng vấn tuyển dụng'
        },
        {
          id: 'act2',
          name: 'Tham gia tuyên truyền chủ trương của Đảng, Nhà nước,...',
          points: 4,
          criteriaGroupId: 3,
          criterionSubCode: 'C3_TUYENTRUYEN',
          date: '2027-01-12',
          participated: false,
          estimatedHours: 2,
          description: 'Tuyên truyền phổ biến chính sách pháp luật'
        },
        {
          id: 'act3',
          name: 'Tham gia các giải thể thao được tổ chức bởi đơn vị hợp pháp',
          points: 6,
          criteriaGroupId: 5,
          criterionSubCode: 'C5_THETHAO',
          date: '2027-01-17',
          participated: false,
          estimatedHours: 3,
          description: 'Hội thao sinh viên Bách Khoa Marathon'
        },
        {"id": "act201", "name": "Seminar nghiên cứu khoa học sinh viên", "points": 5, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO201", "date": "2027-01-09", "participated": false, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
        {"id": "act202", "name": "Đại hội Liên chi đoàn", "points": 2, "criteriaGroupId": 2, "criterionSubCode": "C2_DEMO202", "date": "2026-10-04", "participated": true, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
        {"id": "act203", "name": "Hiến máu Chủ nhật đỏ", "points": 4, "criteriaGroupId": 4, "criterionSubCode": "C4_DEMO203", "date": "2027-01-10", "participated": false, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act204", "name": "Chiến dịch tình nguyện mùa đông", "points": 5, "criteriaGroupId": 3, "criterionSubCode": "C3_DEMO204", "date": "2027-01-16", "participated": false, "estimatedHours": 8, "description": "Dữ liệu minh họa"},
        {"id": "act205", "name": "Câu lạc bộ tiếng Anh học thuật", "points": 3, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO205", "date": "2026-11-08", "participated": true, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act206", "name": "Giải cầu lông cấp Trường", "points": 3, "criteriaGroupId": 5, "criterionSubCode": "C5_DEMO206", "date": "2027-01-23", "participated": false, "estimatedHours": 4, "description": "Dữ liệu minh họa"},
        {"id": "act207", "name": "Tập huấn phòng cháy chữa cháy", "points": 2, "criteriaGroupId": 2, "criterionSubCode": "C2_DEMO207", "date": "2027-01-06", "participated": false, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
        {"id": "act208", "name": "Đêm nhạc chào tân sinh viên", "points": 2, "criteriaGroupId": 5, "criterionSubCode": "C5_DEMO208", "date": "2026-10-25", "participated": true, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
        {"id": "act209", "name": "Tham quan thực tế nhà máy hóa chất", "points": 4, "criteriaGroupId": 1, "criterionSubCode": "C1_DEMO209", "date": "2027-02-20", "participated": false, "estimatedHours": 6, "description": "Dữ liệu minh họa"},
        {"id": "act210", "name": "Ngày hội đổi sách", "points": 2, "criteriaGroupId": 4, "criterionSubCode": "C4_DEMO210", "date": "2027-01-30", "participated": false, "estimatedHours": 2, "description": "Dữ liệu minh họa"},
        {"id": "act211", "name": "Cuộc thi Olympic các môn lý luận chính trị", "points": 4, "criteriaGroupId": 3, "criterionSubCode": "C3_DEMO211", "date": "2027-03-07", "participated": false, "estimatedHours": 3, "description": "Dữ liệu minh họa"},
      ],
      notifications: [
        'Bổ sung hoạt động "Tham gia hội thảo tăng cường kĩ năng mềm" (+3đ) - SESIKO JOBFAIR - NGÀY HỘI HƯỚNG NGHIỆP'
      ]
    }
  ],
  scholarships: [
    {
      id: 'sch1',
      name: 'Học bổng KKHT kỳ 2026.1',
      deadline: '2026-06-30',
      minGpa: 2.50,
      minTrainingPoint: 70,
      description: 'Học bổng Khuyến khích học tập ĐHBK Hà Nội xét tự động theo kỳ',
      isAutoKkht: true,
      estimatedProbability: 90,
      historicalCutoffGpa: 3.40,
      historicalCutoffTp: 85,
      documents: [
        { id: 'd1', title: 'Không cần nộp hồ sơ (Hệ thống trường xét tự động)', checked: true }
      ]
    },
    {
      id: 'sch2',
      name: 'Học bổng Trần Đại Nghĩa',
      deadline: 'T4/2026',
      minGpa: 3.20,
      minTrainingPoint: 80,
      description: 'Học bổng tài năng khoa học kỹ thuật trẻ',
      isAutoKkht: false,
      estimatedProbability: 30,
      historicalCutoffGpa: 3.65,
      historicalCutoffTp: 90,
      documents: [
        { id: 'd2', title: 'Bảng điểm có dấu đỏ (Xin P. Đào tạo trước 7 ngày)', checked: false },
        { id: 'd3', title: 'Báo cáo thành tích nghiên cứu khoa học / đồ án', checked: false },
        { id: 'd4', title: 'Thư giới thiệu của giảng viên hướng dẫn', checked: true }
      ]
    },
    {
      id: 'sch3',
      name: 'Học bổng doanh nghiệp DENSO',
      deadline: 'T8/2026',
      minGpa: 3.00,
      minTrainingPoint: 75,
      description: 'Học bổng hỗ trợ sinh viên kỹ thuật từ Tập đoàn DENSO',
      isAutoKkht: false,
      estimatedProbability: 80,
      historicalCutoffGpa: 3.20,
      historicalCutoffTp: 80,
      documents: [
        { id: 'd5', title: 'Bảng điểm chính thức kỳ gần nhất (Xin trước 7 ngày)', checked: true },
        { id: 'd6', title: 'CV cá nhân giới thiệu kỹ năng chuyên ngành (PDF)', checked: false },
        { id: 'd7', title: 'Bài luận: Định hướng nghề nghiệp tại DENSO', checked: false }
      ]
    }
  ]
};
