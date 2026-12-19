/**
 * Dữ liệu mẫu ban đầu nạp sẵn chuẩn xác theo 4 wireframe vẽ tay
 */
const DEFAULT_SAMPLE_DATA = {
  currentSemesterId: '2025.2',
  trainingPointStrategy: 'LOWER_OF_TWO',
  semesters: [
    {
      id: '2024.2',
      name: 'Kỳ 2024.2',
      trainingPointCurrent: 85,
      trainingPointPrevious: 82,
      targetTrainingPoint: 90,
      courses: [
        { code: 'MI1111', name: 'Giải tích I', credits: 4, midtermWeight: 30, finalWeight: 70, midtermGrade: 9.0, finalGrade: 8.0, expectedFinalGrade: null, countInGpa: true, chapters: [], homeworks: [] },
        { code: 'MI1141', name: 'Đại số', credits: 3, midtermWeight: 30, finalWeight: 70, midtermGrade: 8.5, finalGrade: 8.5, expectedFinalGrade: null, countInGpa: true, chapters: [], homeworks: [] }
      ],
      activities: [],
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
            { id: 'hw1', title: 'Bài tập tích phân 2 lớp', dueDate: '2026-10-30', completed: true }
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
          homeworks: []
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
            { id: 'hw4', title: 'Hoàn thành SBT 3.4.2', dueDate: '2026-10-26', completed: true }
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
            { id: 'hw6', title: 'Làm Assignment 22.34,...', dueDate: '2026-10-26', completed: false }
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
            { id: 'hw7', title: 'Tính nồng độ dung dịch chuẩn', dueDate: '2026-10-27', completed: false }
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
          date: '2026-05-15',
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
          date: '2026-05-20',
          participated: false,
          estimatedHours: 3,
          description: 'Hội thao sinh viên Bách Khoa Marathon'
        }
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
