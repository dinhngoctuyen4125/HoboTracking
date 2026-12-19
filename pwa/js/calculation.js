/**
 * CalculationService & ProbabilityEstimator & NotificationService (JavaScript)
 */

const CalculationService = {
  validateScore(score, fieldName = 'Điểm') {
    if (isNaN(score) || score < 0 || score > 10) {
      throw new Error(`${fieldName} phải nằm trong khoảng [0.0 - 10.0]`);
    }
  },

  validateGpa(gpa, fieldName = 'GPA') {
    if (isNaN(gpa) || gpa < 0 || gpa > 4.0) {
      throw new Error(`${fieldName} phải nằm trong khoảng [0.0 - 4.0]`);
    }
  },

  validateTrainingPoint(tp, fieldName = 'Điểm rèn luyện') {
    if (isNaN(tp) || tp < 0 || tp > 100) {
      throw new Error(`${fieldName} phải nằm trong khoảng [0 - 100]`);
    }
  },

  validateCredits(credits) {
    if (isNaN(credits) || credits <= 0 || credits > 24) {
      throw new Error('Số tín chỉ phải nằm trong khoảng [1 - 24]');
    }
  },

  validateWeights(w1, w2) {
    const n1 = Number(w1);
    const n2 = Number(w2);
    if (isNaN(n1) || isNaN(n2) || n1 < 0 || n2 < 0) {
      throw new Error('Trọng số quá trình và cuối kỳ không được âm');
    }
    if (Math.abs((n1 + n2) - 100.0) > 0.01) {
      throw new Error(`Tổng trọng số quá trình và cuối kỳ phải bằng 100% (hiện tại: ${n1 + n2}%)`);
    }
  },

  calculateCourseScore10(midterm, midWeight, finalGrade, finalWeight) {
    this.validateScore(midterm, 'Điểm quá trình');
    this.validateScore(finalGrade, 'Điểm cuối kỳ');
    this.validateWeights(midWeight, finalWeight);

    const score = (midterm * midWeight + finalGrade * finalWeight) / 100.0;
    return Math.round(score * 100) / 100;
  },

  convertToLetterGrade(score10) {
    const clamped = Math.max(0, Math.min(10, Math.round(score10 * 10) / 10));
    for (const rule of RegulationsConfig.GRADE_CONVERSION_TABLE) {
      if (clamped >= rule.min && clamped <= rule.max) {
        return rule.letter;
      }
    }
    return score10 < 4.0 ? 'F' : 'A+';
  },

  convertToGrade4(score10) {
    const clamped = Math.max(0, Math.min(10, Math.round(score10 * 10) / 10));
    for (const rule of RegulationsConfig.GRADE_CONVERSION_TABLE) {
      if (clamped >= rule.min && clamped <= rule.max) {
        return rule.gpa4;
      }
    }
    return 0.0;
  },

  getCourseScore10(course) {
    const effectiveFinal = course.finalGrade !== null ? course.finalGrade : course.expectedFinalGrade;
    if (course.midtermGrade === null || effectiveFinal === null || effectiveFinal === undefined) {
      return null;
    }
    return this.calculateCourseScore10(
      course.midtermGrade, course.midtermWeight,
      effectiveFinal, course.finalWeight
    );
  },

  getCourseGrade4(course) {
    const s10 = this.getCourseScore10(course);
    if (s10 === null) return 0.0;
    return this.convertToGrade4(s10);
  },

  calculateSemesterGpa(semester) {
    if (!semester || !semester.courses || semester.courses.length === 0) return 0.0;

    let totalPoints = 0;
    let totalCredits = 0;

    for (const c of semester.courses) {
      if (c.countInGpa) {
        const effectiveFinal = c.finalGrade !== null ? c.finalGrade : c.expectedFinalGrade;
        if (c.midtermGrade !== null && effectiveFinal !== null && effectiveFinal !== undefined) {
          const g4 = this.getCourseGrade4(c);
          totalPoints += g4 * c.credits;
          totalCredits += c.credits;
        }
      }
    }

    if (totalCredits === 0) return 0.0;
    return Math.round((totalPoints / totalCredits) * 100) / 100;
  },

  calculateCumulativeCpa(semesters) {
    if (!semesters || semesters.length === 0) return 0.0;

    let totalPoints = 0;
    let totalCredits = 0;

    for (const sem of semesters) {
      if (sem.courses) {
        for (const c of sem.courses) {
          if (c.countInGpa) {
            const effectiveFinal = c.finalGrade !== null ? c.finalGrade : c.expectedFinalGrade;
            if (c.midtermGrade !== null && effectiveFinal !== null && effectiveFinal !== undefined) {
              const g4 = this.getCourseGrade4(c);
              totalPoints += g4 * c.credits;
              totalCredits += c.credits;
            }
          }
        }
      }
    }

    if (totalCredits === 0) return 0.0;
    return Math.round((totalPoints / totalCredits) * 100) / 100;
  },

  calculateCumulativeCredits(semesters) {
    if (!semesters) return 0;
    let total = 0;
    for (const sem of semesters) {
      if (sem.courses) {
        for (const c of sem.courses) {
          const eff = c.finalGrade !== null ? c.finalGrade : c.expectedFinalGrade;
          if (c.countInGpa && c.midtermGrade !== null && eff !== null && eff !== undefined) {
            total += c.credits;
          }
        }
      }
    }
    return total;
  },

  calculateGradeDistribution(semester) {
    const dist = {};
    RegulationsConfig.GRADE_CONVERSION_TABLE.forEach(r => { dist[r.letter] = 0; });
    if (!semester || !semester.courses) return dist;
    for (const c of semester.courses) {
      const s10 = this.getCourseScore10(c);
      if (s10 !== null) {
        const letter = this.convertToLetterGrade(s10);
        dist[letter] = (dist[letter] || 0) + 1;
      }
    }
    return dist;
  },

  calculateRequiredFinalExamGrades(semester, targetGpa) {
    const result = {};
    if (!semester || !semester.courses) return result;

    let totalCredits = 0;
    let currentPoints = 0;
    const unGraded = [];

    for (const c of semester.courses) {
      if (c.countInGpa && c.midtermGrade !== null && c.midtermGrade !== undefined) {
        totalCredits += c.credits;
        if (c.finalGrade !== null && c.finalGrade !== undefined) {
          currentPoints += this.getCourseGrade4(c) * c.credits;
        } else {
          unGraded.push(c);
        }
      }
    }

    if (totalCredits === 0 || unGraded.length === 0) return result;

    const requiredPoints = targetGpa * totalCredits - currentPoints;
    const unGradedCredits = unGraded.reduce((sum, c) => sum + c.credits, 0);
    if (unGradedCredits === 0) return result;

    const avgGpa4Needed = requiredPoints / unGradedCredits;

    for (const c of unGraded) {
      let minScore10 = 0.0;
      if (avgGpa4Needed > 4.0) minScore10 = 10.1;
      else if (avgGpa4Needed > 3.5) minScore10 = 8.5;
      else if (avgGpa4Needed > 3.0) minScore10 = 8.0;
      else if (avgGpa4Needed > 2.5) minScore10 = 7.0;
      else if (avgGpa4Needed > 2.0) minScore10 = 6.5;
      else if (avgGpa4Needed > 1.5) minScore10 = 5.5;
      else if (avgGpa4Needed > 1.0) minScore10 = 5.0;
      else if (avgGpa4Needed > 0.0) minScore10 = 4.0;

      if (minScore10 > 10.0) {
        result[c.code] = -1;
        continue;
      }
      if (c.finalWeight <= 0) {
        const midOnly = (c.midtermGrade * c.midtermWeight) / 100.0;
        result[c.code] = midOnly >= minScore10 ? 0 : -1;
        continue;
      }

      const reqFinal = (minScore10 * 100.0 - c.midtermGrade * c.midtermWeight) / c.finalWeight;
      const rounded = Math.round(reqFinal * 10) / 10;

      if (rounded > 10.0) {
        result[c.code] = -1; // Không khả thi
      } else {
        result[c.code] = Math.max(0, rounded);
      }
    }

    return result;
  },

  simulateGpaWithHypotheticalFinalGrade(semester, hypotheticalScore) {
    if (!semester || !semester.courses) return 0.0;

    let totalPoints = 0;
    let totalCredits = 0;

    for (const c of semester.courses) {
      if (c.countInGpa && c.midtermGrade !== null) {
        const finalToUse = c.finalGrade !== null ? c.finalGrade : hypotheticalScore;
        const s10 = this.calculateCourseScore10(c.midtermGrade, c.midtermWeight, finalToUse, c.finalWeight);
        const g4 = this.convertToGrade4(s10);
        totalPoints += g4 * c.credits;
        totalCredits += c.credits;
      }
    }

    if (totalCredits === 0) return 0.0;
    return Math.round((totalPoints / totalCredits) * 100) / 100;
  },

  // THAY ĐỔI 2: Chế độ thử Kịch bản xấu (Mô phỏng rủi ro nếu bị điểm C, D hoặc F)
  simulateWorstCase(semester, targetCourseCode, lowGradeType) {
    if (!semester || !semester.courses) return null;

    let totalPoints = 0;
    let totalCredits = 0;

    let assignedGpa4 = 2.0; // Mặc định điểm C (2.0)
    if (lowGradeType === 'D') assignedGpa4 = 1.0;
    else if (lowGradeType === 'F') assignedGpa4 = 0.0;

    let targetCourseName = targetCourseCode;

    for (const c of semester.courses) {
      if (!c.countInGpa) continue;
      if (c.code === targetCourseCode) {
        targetCourseName = c.name;
        totalCredits += c.credits;
        totalPoints += assignedGpa4 * c.credits;
      } else {
        const effectiveFinal = c.finalGrade !== null && c.finalGrade !== undefined ? c.finalGrade : c.expectedFinalGrade;
        if (c.midtermGrade !== null && c.midtermGrade !== undefined && effectiveFinal !== null && effectiveFinal !== undefined) {
          totalCredits += c.credits;
          const s10 = this.calculateCourseScore10(c.midtermGrade, c.midtermWeight, effectiveFinal, c.finalWeight);
          totalPoints += this.convertToGrade4(s10) * c.credits;
        }
      }
    }

    if (totalCredits === 0) return null;
    const droppedGpa = Math.round((totalPoints / totalCredits) * 100) / 100;

    let lostScholarship;
    if (droppedGpa < 2.50) lostScholarship = 'Mất TOÀN BỘ học bổng (GPA < 2.50)';
    else if (droppedGpa < 3.20) lostScholarship = 'Mất học bổng Loại B, tụt xuống Loại C';
    else if (droppedGpa < 3.60) lostScholarship = 'Mất học bổng Loại A, tụt xuống Loại B';
    else lostScholarship = 'Vẫn đủ ngưỡng học bổng Loại A (GPA >= 3.60)';

    return {
      courseName: targetCourseName,
      droppedGpa,
      lostScholarship
    };
  },

  calculateCriteriaGroupScores(semester) {
    const colors = { 1: '#991B1B', 2: '#2563EB', 3: '#D97706', 4: '#059669', 5: '#7C3AED' };
    const groups = RegulationsConfig.CRITERIA_GROUPS.map(g => ({
      id: g.id, name: g.name, max: g.max, score: 0, color: colors[g.id] || '#991B1B'
    }));
    if (!semester) return groups;

    const totalTp = Math.max(0, Math.min(100, Math.round(semester.trainingPointCurrent || 0)));
    if (totalTp === 0) return groups;

    const actByGroup = {};
    let totalActCredited = 0;
    for (const act of (semester.activities || [])) {
      if (act.participated) {
        const credited = Math.max(0, act.creditedPoints ?? act.points ?? 0);
        if (credited > 0) {
          actByGroup[act.criteriaGroupId] = (actByGroup[act.criteriaGroupId] || 0) + credited;
          totalActCredited += credited;
        }
      }
    }

    let allocated = 0;
    if (totalActCredited <= totalTp) {
      for (const g of groups) {
        const pts = Math.min(g.max, actByGroup[g.id] || 0);
        g.score = pts;
        allocated += pts;
      }
    }

    const remaining = totalTp - allocated;
    const totalRoom = groups.reduce((sum, g) => sum + (g.max - g.score), 0);
    if (remaining <= 0 || totalRoom <= 0) return groups;

    const remainders = [];
    let distributed = 0;
    for (const g of groups) {
      const room = g.max - g.score;
      if (room <= 0) {
        remainders.push({ g, rem: -1 });
        continue;
      }
      const exact = (remaining * room) / totalRoom;
      const floor = Math.min(room, Math.floor(exact));
      g.score += floor;
      distributed += floor;
      remainders.push({ g, rem: exact - floor });
    }

    let leftover = remaining - distributed;
    remainders.sort((a, b) => b.rem - a.rem);
    for (const item of remainders) {
      if (leftover <= 0) break;
      if (item.g.score < item.g.max) {
        item.g.score += 1;
        leftover -= 1;
      }
    }

    return groups;
  }
};

const ProbabilityEstimator = {
  resolveEffectiveTrainingPoint(currentTp, previousTp, strategy) {
    switch (strategy) {
      case 'CURRENT':
        return currentTp;
      case 'AVERAGE':
        return Math.round((currentTp + previousTp) / 2);
      case 'LOWER_OF_TWO':
      default:
        return Math.min(currentTp, previousTp);
    }
  },

  estimateProbability(studentGpa, studentTp, minGpa, minTp, benchmarkGpa, benchmarkTp) {
    if (studentGpa < minGpa || studentTp < minTp) {
      return 0.0;
    }

    const benchGpa = (benchmarkGpa && benchmarkGpa >= minGpa) ? benchmarkGpa : (minGpa + 0.15);
    const benchTp = (benchmarkTp && benchmarkTp >= minTp) ? benchmarkTp : (minTp + 3);

    let gpaFactor;
    if (studentGpa >= benchGpa) {
      const margin = studentGpa - benchGpa;
      gpaFactor = 0.85 + Math.min(0.15, margin * 0.5);
    } else {
      const range = benchGpa - minGpa;
      const progress = range > 0 ? (studentGpa - minGpa) / range : 0.5;
      gpaFactor = 0.50 + progress * 0.35;
    }

    let tpFactor;
    if (studentTp >= benchTp) {
      const margin = studentTp - benchTp;
      tpFactor = 0.85 + Math.min(0.15, margin * 0.03);
    } else {
      const range = benchTp - minTp;
      const progress = range > 0 ? (studentTp - minTp) / range : 0.5;
      tpFactor = 0.50 + progress * 0.35;
    }

    const totalProb = (gpaFactor * 0.65 + tpFactor * 0.35) * 100.0;
    return Math.round(Math.max(10, Math.min(99, totalProb)));
  },

  evaluateKkht(studentGpa, currentTp, prevTp, strategy, semester, customBenchmarkGpa = null, customBenchmarkTp = null) {
    const effectiveTp = this.resolveEffectiveTrainingPoint(currentTp, prevTp, strategy);
    const thresholds = RegulationsConfig.SCHOLARSHIP_THRESHOLDS;
    const clamp = (v, min, max) => Math.max(min, Math.min(max, v));

    const gpaDelta = (customBenchmarkGpa !== null && customBenchmarkGpa !== undefined)
      ? (customBenchmarkGpa - thresholds.B.benchGpa) : 0;
    const tpDelta = (customBenchmarkTp !== null && customBenchmarkTp !== undefined)
      ? (customBenchmarkTp - thresholds.B.benchTp) : 0;

    const benchGpaA = clamp(thresholds.A.benchGpa + gpaDelta, thresholds.A.minGpa, 4.0);
    const benchTpA = Math.round(clamp(thresholds.A.benchTp + tpDelta, thresholds.A.minTp, 100));
    const benchGpaB = clamp(thresholds.B.benchGpa + gpaDelta, thresholds.B.minGpa, 4.0);
    const benchTpB = Math.round(clamp(thresholds.B.benchTp + tpDelta, thresholds.B.minTp, 100));
    const benchGpaC = clamp(thresholds.C.benchGpa + gpaDelta, thresholds.C.minGpa, 4.0);
    const benchTpC = Math.round(clamp(thresholds.C.benchTp + tpDelta, thresholds.C.minTp, 100));

    const res = {
      gpa: studentGpa,
      tp: effectiveTp,
      A: {
        eligibleGpa: studentGpa >= thresholds.A.minGpa,
        eligibleTp: effectiveTp >= thresholds.A.minTp,
        missingGpa: Math.max(0, Math.round((thresholds.A.minGpa - studentGpa) * 100) / 100),
        missingTp: Math.max(0, thresholds.A.minTp - effectiveTp),
        prob: this.estimateProbability(studentGpa, effectiveTp, thresholds.A.minGpa, thresholds.A.minTp, benchGpaA, benchTpA)
      },
      B: {
        eligibleGpa: studentGpa >= thresholds.B.minGpa,
        eligibleTp: effectiveTp >= thresholds.B.minTp,
        missingGpa: Math.max(0, Math.round((thresholds.B.minGpa - studentGpa) * 100) / 100),
        missingTp: Math.max(0, thresholds.B.minTp - effectiveTp),
        prob: this.estimateProbability(studentGpa, effectiveTp, thresholds.B.minGpa, thresholds.B.minTp, benchGpaB, benchTpB)
      },
      C: {
        eligibleGpa: studentGpa >= thresholds.C.minGpa,
        eligibleTp: effectiveTp >= thresholds.C.minTp,
        missingGpa: Math.max(0, Math.round((thresholds.C.minGpa - studentGpa) * 100) / 100),
        missingTp: Math.max(0, thresholds.C.minTp - effectiveTp),
        prob: this.estimateProbability(studentGpa, effectiveTp, thresholds.C.minGpa, thresholds.C.minTp, benchGpaC, benchTpC)
      }
    };

    // Tự sinh lời kết luận
    let conclusion = '';
    // Xét từ loại cao nhất xuống, vì đạt loại A thì cũng đủ B và C
    if (res.A.prob >= 70) {
      conclusion = `Chúc mừng! Khả năng đạt học bổng Loại A của bạn rất cao (~${res.A.prob}%). `;
    } else if (res.A.prob > 0) {
      conclusion = `GPA của bạn có khả năng đạt loại B tới ${res.B.prob}%, tuy nhiên cơ hội đạt loại A chỉ khoảng ${res.A.prob}%. `;
    } else if (res.B.prob >= 70) {
      conclusion = `Khả năng đạt học bổng Loại B của bạn cao (~${res.B.prob}%). `;
    } else if (res.B.prob > 0) {
      conclusion = `GPA của bạn có khả năng đạt loại C tới ${res.C.prob}%, tuy nhiên cơ hội đạt loại B chỉ khoảng ${res.B.prob}%. `;
    } else if (res.C.prob > 0) {
      conclusion = `Bạn đang có cơ hội đạt học bổng Loại C (~${res.C.prob}%). `;
    } else {
      conclusion = `Hiện tại bạn chưa đủ điều kiện tối thiểu để xét học bổng KKHT. `;
    }

    if (!res.A.eligibleTp && res.A.eligibleGpa) {
      conclusion += `Điểm rèn luyện còn thiếu ${res.A.missingTp} điểm để đủ loại A.`;
    } else if (!res.B.eligibleTp && res.B.eligibleGpa) {
      conclusion += `Điểm rèn luyện còn thiếu ${res.B.missingTp} điểm để đủ loại B.`;
    } else if (!res.C.eligibleGpa) {
      conclusion += `GPA còn thiếu ${res.C.missingGpa.toFixed(2)} điểm để chạm ngưỡng Loại C.`;
    }

    res.conclusionText = conclusion.trim();

    // Gợi ý hành động từ Chức năng 3 (ưu tiên hoạt động dự định có hiệu suất cao nhất)
    const planned = (semester?.activities || []).filter(a => !a.participated)
      .sort((a, b) => (b.points / (b.estimatedHours || 1)) - (a.points / (a.estimatedHours || 1)));
    const activityHint = planned.length > 0
      ? `Ưu tiên tham gia "${planned[0].name}" (+${planned[0].points}đ) ở mục Điểm rèn luyện.`
      : 'Hãy tham gia thêm hoạt động ngoại khóa phù hợp ở mục Điểm rèn luyện để cộng thêm điểm.';

    if (res.A.missingTp > 0 && res.A.eligibleGpa) {
      res.actionSuggestion = `Gợi ý hành động: Điểm rèn luyện còn thiếu ${res.A.missingTp} điểm để đạt Loại A. ${activityHint}`;
    } else if (res.B.missingTp > 0 && res.B.eligibleGpa) {
      res.actionSuggestion = `Gợi ý hành động: Bổ sung ngay ${res.B.missingTp} điểm rèn luyện để mở khóa học bổng Loại B. ${activityHint}`;
    } else if (res.A.missingGpa > 0 && res.A.missingGpa <= 0.3) {
      res.actionSuggestion = `Gợi ý hành động: GPA chỉ cách Loại A ${res.A.missingGpa.toFixed(2)} điểm. Dùng tính năng 'Điểm cuối kỳ cần đạt' ở màn GPA để đặt mục tiêu cho các môn chưa thi.`;
    } else {
      res.actionSuggestion = `Gợi ý hành động: Tiếp tục duy trì phong độ và hoàn thành bài tập về nhà đúng hạn để giữ vững GPA.`;
    }

    return res;
  }
};

const NotificationService = {
  daysUntilDue(dueDateStr, nowDate = new Date()) {
    if (!dueDateStr || typeof dueDateStr !== 'string') return null;
    const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(dueDateStr.trim());
    if (!match) return null;
    const dueLocal = new Date(Number(match[1]), Number(match[2]) - 1, Number(match[3]));
    const todayLocal = new Date(nowDate.getFullYear(), nowDate.getMonth(), nowDate.getDate());
    return Math.round((dueLocal - todayLocal) / (1000 * 60 * 60 * 24));
  },

  scan(semester, scholarships) {
    const alerts = [];
    if (semester && semester.courses) {
      const now = new Date();
      for (const c of semester.courses) {
        if (c.homeworks) {
          for (const hw of c.homeworks) {
            if (!hw.completed && hw.dueDate) {
              const diffDays = this.daysUntilDue(hw.dueDate, now);
              if (diffDays === null) continue;
              if (diffDays < 0) {
                alerts.push({ type: 'DANGER', text: `Môn ${c.name}: '${hw.title}' đã quá hạn (${hw.dueDate})!` });
              } else if (diffDays <= 1) {
                alerts.push({ type: 'WARNING', text: `Môn ${c.name}: '${hw.title}' sắp đến hạn (${hw.dueDate})!` });
              }
            }
          }
        }
      }
    }
    if (scholarships) {
      for (const sch of scholarships) {
        if (sch.deadline && sch.deadline.trim()) {
          alerts.push({ type: 'INFO', text: `Học bổng '${sch.name}' có hạn chót: ${sch.deadline}` });
        }
      }
    }
    return alerts;
  }
};
