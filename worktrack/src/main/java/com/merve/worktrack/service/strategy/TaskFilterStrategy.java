
package com.merve.worktrack.service.strategy;

import com.merve.worktrack.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskFilterStrategy {

    boolean supports(String status);

    Page<Task> filter(Pageable pageable);
}
