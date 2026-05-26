package employee.management.system.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import employee.management.system.entity.AttendanceLog;
import employee.management.system.model.ActiveWorkerDto;

import lombok.RequiredArgsConstructor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RedisActiveWorkerService {

    private static final Logger log =
            LogManager.getLogger(RedisActiveWorkerService.class);

    private static final String ACTIVE_KEY_PREFIX = "active_worker:";
    private static final Duration TTL = Duration.ofHours(16);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    public RedisActiveWorkerService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
	}

	public void addActiveWorker(AttendanceLog attendanceLog) {

        try {

            ActiveWorkerDto dto = new ActiveWorkerDto(
                    attendanceLog.getWorker().getId(),
                    attendanceLog.getWorker().getName(),
                    attendanceLog.getWorker().getDesignation().name(),
                    attendanceLog.getSite().getId(),
                    attendanceLog.getSite().getSiteName(),
                    attendanceLog.getClockIn()
            );

            String key =
                    ACTIVE_KEY_PREFIX + attendanceLog.getWorker().getId();

            String value = objectMapper.writeValueAsString(dto);

            redisTemplate.opsForValue().set(key, value, TTL);

            log.info(
                    "Worker {} added to active cache",
                    attendanceLog.getWorker().getId()
            );

        } catch (Exception e) {

            log.warn(
                    "Redis unavailable — could not cache active worker {}: {}",
                    attendanceLog.getWorker().getId(),
                    e.getMessage()
            );
        }
    }

    public void removeActiveWorker(Long workerId) {

        try {

            redisTemplate.delete(ACTIVE_KEY_PREFIX + workerId);

            log.info(
                    "Worker {} removed from active cache",
                    workerId
            );

        } catch (Exception e) {

            log.warn(
                    "Redis unavailable — could not remove worker {} from cache: {}",
                    workerId,
                    e.getMessage()
            );
        }
    }

    public boolean isWorkerActive(Long workerId) {

        try {

            return Boolean.TRUE.equals(
                    redisTemplate.hasKey(ACTIVE_KEY_PREFIX + workerId)
            );

        } catch (Exception e) {

            log.warn(
                    "Redis unavailable — isWorkerActive check failed for worker {}",
                    workerId
            );

            return false;
        }
    }

    public List<ActiveWorkerDto> getAllActiveWorkers() {

        List<ActiveWorkerDto> result = new ArrayList<>();

        try {

            Set<String> keys =
                    redisTemplate.keys(ACTIVE_KEY_PREFIX + "*");

            if (keys == null || keys.isEmpty()) {
                return result;
            }

            for (String key : keys) {

                String value =
                        redisTemplate.opsForValue().get(key);

                if (value != null) {

                    ActiveWorkerDto dto =
                            objectMapper.readValue(
                                    value,
                                    ActiveWorkerDto.class
                            );

                    result.add(dto);
                }
            }

            log.info(
                    "Fetched {} active workers from Redis cache",
                    result.size()
            );

        } catch (Exception e) {

            log.warn(
                    "Redis unavailable — returning empty active worker list: {}",
                    e.getMessage()
            );
        }

        return result;
    }

    public void invalidateWorkerCache(Long workerId) {

        try {

            redisTemplate.delete(ACTIVE_KEY_PREFIX + workerId);

            log.info(
                    "Cache invalidated for worker {}",
                    workerId
            );

        } catch (Exception e) {

            log.warn(
                    "Redis unavailable — cache invalidation skipped for worker {}",
                    workerId
            );
        }
    }
}