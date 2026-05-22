# API

统一响应格式：

```json
{
  "success": true,
  "message": "ok",
  "data": {}
}
```

## 科室

- `GET /api/departments`
- `POST /api/departments`
- `PUT /api/departments/{id}`
- `DELETE /api/departments/{id}`

## 医生

- `GET /api/doctors?departmentId=&keyword=`
- `POST /api/doctors`
- `PUT /api/doctors/{id}`
- `DELETE /api/doctors/{id}`

## 患者

- `GET /api/patients?keyword=`
- `POST /api/patients`
- `PUT /api/patients/{id}`
- `DELETE /api/patients/{id}`

## 排班

- `GET /api/schedules?doctorId=&from=2026-05-22&to=2026-05-31`
- `POST /api/schedules`
- `PUT /api/schedules/{id}`
- `DELETE /api/schedules/{id}`

## 挂号

- `GET /api/appointments?status=&visitDate=&patientId=`
- `POST /api/appointments`
- `POST /api/appointments/{id}/cancel`
- `POST /api/appointments/{id}/complete`

## 看板

- `GET /api/dashboard/stats`
