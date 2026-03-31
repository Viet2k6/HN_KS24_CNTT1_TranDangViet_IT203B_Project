package model;

public class BookingDetail {
    private int detailId;
    private int bookingId;
    private Integer equipmentId;
    private Integer serviceId;
    private int quantity;

    public BookingDetail() {
    }

    public BookingDetail(int detailId, int bookingId, Integer equipmentId, Integer serviceId, int quantity) {
        this.detailId = detailId;
        this.bookingId = bookingId;
        this.equipmentId = equipmentId;
        this.serviceId = serviceId;
        this.quantity = quantity;
    }

    public int getDetailId() {
        return detailId;
    }

    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}