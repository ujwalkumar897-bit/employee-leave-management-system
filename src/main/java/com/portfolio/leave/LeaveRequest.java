package com.portfolio.leave;
import java.time.LocalDate;
public record LeaveRequest(Long id,String employee,LocalDate startDate,LocalDate endDate,String reason,String status){}
