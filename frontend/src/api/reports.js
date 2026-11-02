import api from './client'

export const defectReport = (groupBy, component) =>
  api
    .get('/reports/defects', { params: { groupBy, ...(component ? { component } : {}) } })
    .then((r) => r.data)
