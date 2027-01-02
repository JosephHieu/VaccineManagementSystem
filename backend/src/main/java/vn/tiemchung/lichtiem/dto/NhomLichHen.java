package vn.tiemchung.lichtiem.dto;

/** Hai phần của trang lịch hẹn. */
public enum NhomLichHen {
    /** Gồm cả lịch trung tâm vừa hủy mà ngày tiêm chưa qua. */
    SAP_TOI,
    /** Ngày tiêm đã qua, hoặc khách đã tự hủy. */
    DA_QUA
}
