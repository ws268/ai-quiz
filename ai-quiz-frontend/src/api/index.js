import request from '../utils/request'

export const questionApi = {
  getPage(params) { return request.get('/api/questions/page', { params }) },
  getById(id) { return request.get(`/api/questions/${id}`) },
  add(data) { return request.post('/api/questions', data) },
  update(data) { return request.put('/api/questions', data) },
  delete(id) { return request.delete(`/api/questions/${id}`) }
}

export const examApi = {
  getPage(params) { return request.get('/api/exams/page', { params }) },
  getById(id) { return request.get(`/api/exams/${id}`) },
  getForTaking(id) { return request.get(`/api/exams/${id}/taking`) },
  create(data) { return request.post('/api/exams', data) },
  update(data) { return request.put('/api/exams', data) },
  delete(id) { return request.delete(`/api/exams/${id}`) },
  assignToClass(data) { return request.post('/api/exams/assign', data) },
  unassignFromClass(examId, classId) { return request.delete(`/api/exams/${examId}/assign/${classId}`) },
  getAssignedClasses(examId) { return request.get(`/api/exams/${examId}/assigned-classes`) },
  getPending() { return request.get('/api/exams/pending') }
}

export const examRecordApi = {
  start(examId) { return request.post(`/api/exam-records/start/${examId}`) },
  submit(recordId, data) { return request.post(`/api/exam-records/submit/${recordId}`, data) },
  getResult(recordId) { return request.get(`/api/exam-records/${recordId}/result`) },
  getMy(params) { return request.get('/api/exam-records/my', { params }) }
}

export const aiApi = {
  generate(data) { return request.post('/api/ai/generate', data) },
  generateAndSave(data) { return request.post('/api/ai/generate-and-save', data) },
  grade(data) { return request.post('/api/ai/grade', data) },
  gradeImage(data) { return request.post('/api/ai/grade-image', data) },
  search(data) { return request.post('/api/ai/search', data) },
  getSearchRecords(params) { return request.get('/api/ai/search-records', { params }) },
  getSearchRecord(id) { return request.get(`/api/ai/search-records/${id}`) },
  validateGenerated(data) { return request.post('/api/ai/validate-generated', data) }
}

export const statisticsApi = {
  getOverview() { return request.get('/api/statistics/overview') },
  getScoreDistribution(examId) { return request.get(`/api/statistics/score/${examId}`) },
  getUserProgress() { return request.get('/api/statistics/user-progress') }
}

export const userApi = {
  getList(params) { return request.get('/api/admin/users', { params }) },
  changePassword(data) { return request.put('/api/user/password', data) },
  deleteUser(id) { return request.delete(`/api/admin/users/${id}`) },
  updateRole(id, role) { return request.put(`/api/admin/users/${id}/role`, null, { params: { role } }) }
}

export const classApi = {
  create(data) { return request.post('/api/classes', data) },
  getTeacherClasses() { return request.get('/api/classes') },
  getDetail(id) { return request.get(`/api/classes/${id}`) },
  delete(id) { return request.delete(`/api/classes/${id}`) },
  getStudents(id) { return request.get(`/api/classes/${id}/students`) },
  removeStudent(classId, studentId) { return request.delete(`/api/classes/${classId}/students/${studentId}`) },
  join(data) { return request.post('/api/classes/join', data) },
  getMyClasses() { return request.get('/api/classes/my') },
  leaveClass(id) { return request.delete(`/api/classes/${id}/leave`) }
}

export const homeworkApi = {
  create(data) { return request.post('/api/homeworks', data) },
  update(data) { return request.put('/api/homeworks', data) },
  delete(id) { return request.delete(`/api/homeworks/${id}`) },
  getList(params) { return request.get('/api/homeworks', { params }) },
  getDetail(id) { return request.get(`/api/homeworks/${id}`) },
  getForTaking(id) { return request.get(`/api/homeworks/${id}/taking`) },
  start(id) { return request.post(`/api/homeworks/${id}/start`) },
  submit(recordId, data) { return request.post(`/api/homework-records/${recordId}/submit`, data) },
  getResult(recordId) { return request.get(`/api/homework-records/${recordId}/result`) },
  getReview(id) { return request.get(`/api/homeworks/${id}/review`) },
  getWrongStats(id) { return request.get(`/api/homeworks/${id}/wrong-stats`) },
  getPending() { return request.get('/api/homeworks/pending') }
}

export const profileApi = {
  getMy() { return request.get('/api/profiles/my') },
  getStudent(studentId) { return request.get(`/api/profiles/${studentId}`) },
  getWeakQuestions() { return request.get('/api/profiles/weak-questions') },
  submitPractice(data) { return request.post('/api/profiles/submit-practice', data) },
  getExamWrongStats(examId) { return request.get(`/api/profiles/exam/${examId}/wrong-stats`) },
  getClassStudentProfiles(classId) { return request.get(`/api/profiles/class/${classId}/students`) }
}
