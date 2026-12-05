package xhu.luy.vms.business.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import xhu.luy.vms.business.entity.Violation;
import xhu.luy.vms.business.mapper.VehicleMapper;
import xhu.luy.vms.business.mapper.ViolationMapper;

/** 首页的统计汇总。 */
@Service
public class StatsService {

    private final VehicleMapper vehicleMapper;
    private final ViolationMapper violationMapper;

    public StatsService(VehicleMapper vehicleMapper, ViolationMapper violationMapper) {
        this.vehicleMapper = vehicleMapper;
        this.violationMapper = violationMapper;
    }

    public Map<String, Object> overview() {
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        LocalDate sixMonthsAgo = monthStart.minusMonths(5);
        List<Violation> recent = violationMapper.selectSince(sixMonthsAgo);

        Map<String, Integer> byMonth = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            byMonth.put(YearMonth.now().minusMonths(i).toString(), 0);
        }
        double monthFine = 0;
        for (Violation v : recent) {
            if (v.getViolationDate() == null) {
                continue;
            }
            byMonth.merge(YearMonth.from(v.getViolationDate()).toString(), 1, Integer::sum);
            if (!v.getViolationDate().isBefore(monthStart)) {
                monthFine += nz(v.getFineByPolice()) + nz(v.getFineByTm());
            }
        }
        long max = byMonth.values().stream().mapToLong(Integer::longValue).max().orElse(1);

        List<Map<String, Object>> monthly = new ArrayList<>();
        byMonth.forEach((month, count) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", Integer.parseInt(month.substring(5)) + "月");
            item.put("count", count);
            item.put("percent", Math.round(count * 100.0 / max));
            monthly.add(item);
        });

        List<Violation> latest = new ArrayList<>(recent);
        latest.removeIf(v -> v.getViolationDate() == null);
        latest.sort(Comparator.comparing(Violation::getId, Comparator.reverseOrder()));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("vehicleCount", vehicleMapper.countAll());
        stats.put("overloadedCount", vehicleMapper.countOverloaded());
        stats.put("violationCount", violationMapper.countAll());
        stats.put("pendingCount", violationMapper.countByStatus(Violation.STATUS_OPEN));
        stats.put("monthFine", String.format("%.2f", monthFine));
        stats.put("monthly", monthly);
        stats.put("recent", latest.subList(0, Math.min(8, latest.size())));
        return stats;
    }

    private static double nz(Double value) {
        return value == null ? 0 : value;
    }
}
