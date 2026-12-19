package vn.edu.hust.hobotracking.controller;

/**
 * Interface chung cho các màn hình con có hỗ trợ quay lại màn hình trước
 */
public interface NavigableController {
    void setBackHandler(Runnable backHandler);
}
