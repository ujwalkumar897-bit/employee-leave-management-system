package com.portfolio.leave;
import java.time.LocalDate;import java.util.*;import java.util.concurrent.atomic.AtomicLong;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/leaves") public class LeaveController{
 public record Create(@NotBlank String employee,@NotNull LocalDate startDate,@NotNull LocalDate endDate,@NotBlank String reason){} public record Decision(@Pattern(regexp="APPROVED|REJECTED") String status){}
 private final Map<Long,LeaveRequest> data=new LinkedHashMap<>();private final AtomicLong ids=new AtomicLong();
 @GetMapping public synchronized List<LeaveRequest> list(){return List.copyOf(data.values());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public synchronized LeaveRequest create(@Valid @RequestBody Create c){if(c.endDate().isBefore(c.startDate()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"End date precedes start date");var r=new LeaveRequest(ids.incrementAndGet(),c.employee(),c.startDate(),c.endDate(),c.reason(),"PENDING");data.put(r.id(),r);return r;}
 @PatchMapping("/{id}/decision") public synchronized LeaveRequest decide(@PathVariable Long id,@Valid @RequestBody Decision d){var old=data.get(id);if(old==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND);if(!old.status().equals("PENDING"))throw new ResponseStatusException(HttpStatus.CONFLICT);var next=new LeaveRequest(old.id(),old.employee(),old.startDate(),old.endDate(),old.reason(),d.status());data.put(id,next);return next;}
}
