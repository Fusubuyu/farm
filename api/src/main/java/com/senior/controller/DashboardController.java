package com.senior.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimaps;
import com.senior.common.Result;
import com.senior.common.enums.GroupType;
import com.senior.common.kits.CollectionKits;
import com.senior.common.kits.DateTimeKits;
import com.senior.domain.model.SysUser;
import com.senior.domain.vo.request.AnimalsQueryVoRequest;
import com.senior.domain.vo.request.ClassifyQueryVoRequest;
import com.senior.domain.vo.request.FodderQueryVoRequest;
import com.senior.domain.vo.request.FodderRecordQueryVoRequest;
import com.senior.domain.vo.request.HouseQueryVoRequest;
import com.senior.domain.vo.request.VaccineRecordQueryVoRequest;
import com.senior.domain.vo.response.AccountGridVoResponse;
import com.senior.domain.vo.response.AnimalsQueryVoResponse;
import com.senior.domain.vo.response.ClassifyQueryVoResponse;
import com.senior.domain.vo.response.DataGridVoResponse;
import com.senior.domain.vo.response.FodderQueryVoResponse;
import com.senior.domain.vo.response.FodderRecordQueryVoResponse;
import com.senior.domain.vo.response.HouseQueryVoResponse;
import com.senior.domain.vo.response.VaccineRecordQueryVoResponse;
import com.senior.domain.model.WeightRecordDo;
import com.senior.service.AnimalsService;
import com.senior.service.ClassifyService;
import com.senior.service.FodderRecordService;
import com.senior.service.FodderService;
import com.senior.service.HouseService;
import com.senior.service.SysUserService;
import com.senior.service.VaccineRecordService;
import com.senior.service.WeightRecordService;
import com.senior.service.GrowthStageConfigService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据大盘 Controller
 */
@Api(tags = "数据大盘接口}")
@RestController
@Slf4j
@RequestMapping("/statistics")
public class DashboardController extends AbstractController {

    private static final int MONTH_INTERVAL = 12;
    private static final int DAY_INTERVAL = 30;
    private static final int DAY_OF_WEEK_INTERVAL = 7;

    @Resource
    private SysUserService sysUserService;
    @Resource
    private FodderService fodderService;
    @Resource
    private HouseService houseService;
    @Resource
    private FodderRecordService fodderRecordService;
    @Resource
    private VaccineRecordService vaccineRecordService;
    @Resource
    private ClassifyService classifyService;
    @Resource
    private AnimalsService animalsService;
    @Resource
    private WeightRecordService weightRecordService;
    @Resource
    private GrowthStageConfigService growthStageConfigService;

    @GetMapping("/accountGrid")
    @ApiOperation(value = "用户数据网格接口")
    public Result<AccountGridVoResponse> accountGrid() {
        long millis = System.currentTimeMillis();
        SysUser query = new SysUser();
        query.setStatus("0");
        Long totalAccount = sysUserService.queryCount(query);
        query.getParams().put("startLoginDate",
                DateTimeKits.format(DateTimeKits.getStartTimeOfDay(millis), DateTimeKits.YYYY_MM_DD_HH_MM_SS));
        query.getParams().put("endLoginDate",
                DateTimeKits.format(millis, DateTimeKits.YYYY_MM_DD_HH_MM_SS));
        Long todayVisitors = sysUserService.queryCount(query);

        SysUser newQuery = new SysUser();
        newQuery.setStatus("0");
        newQuery.getParams().put("beginTime",
                DateTimeKits.format(DateTimeKits.getStartTimeOfDay(millis), DateTimeKits.YYYY_MM_DD_HH_MM_SS));
        newQuery.getParams().put("endTime",
                DateTimeKits.format(millis, DateTimeKits.YYYY_MM_DD_HH_MM_SS));
        Long newAccount = sysUserService.queryCount(newQuery);
        return Result
                .ok(AccountGridVoResponse.builder().newAccountInLastWeek(newAccount).todayVisitors(todayVisitors)
                        .totalAccount(totalAccount)
                        .build());
    }

    @GetMapping("/dataGrid")
    @ApiOperation(value = "实时数据网格接口")
    public Result<DataGridVoResponse> dataGrid() {
        Map<String, Object> hourlyOption = getHourlyFodderRecord();
        Map<String, Object> dailyOption = getDailyVaccineRecord();
        Map<String, Object> weeklyOption = getWeeklyAnimals();
        Map<String, Object> monthlyOption = getMonthlyClassify();
        return Result
                .ok(DataGridVoResponse.builder().hourlyOption(hourlyOption).dailyOption(dailyOption)
                        .weeklyOption(weeklyOption).monthlyOption(monthlyOption)
                        .build());
    }

    @GetMapping("/groupQuery")
    @ApiOperation(value = "每日数据走势接口")
    public Result<Map<String, Object>> groupQuery(Long startTime, Long endTime) {
        // 如果时间范围没传，则默认是最近一个月的时间
        if (startTime == null || endTime == null) {
            startTime = getTargetDayBeginTime(30);
            endTime = System.currentTimeMillis();
        }
        return Result.ok(groupQueryFodder(startTime, endTime));
    }

    /**
     * 饲料 每日数据走势图
     *
     * @return
     */
    private Map<String, Object> groupQueryFodder(Long startTime, Long endTime) {
        List<FodderQueryVoResponse> list = fodderService
                .groupBy(FodderQueryVoRequest.builder().startCreateTime(startTime)
                        .endCreateTime(endTime).groupType(GroupType.DAY).build());
        ImmutableMap<String, FodderQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderQueryVoResponse::getDate);
        List<String> days = getDays(startTime, endTime);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "饲料量走势图");
        map.put("xAxisData", days);
        map.put("seriesName", "饲料量");
        map.put("seriesData", days.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(FodderQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近一周的饲料数据，并按时间段统计每个时间段（每4小时一段）的数据占比
     *
     * @return
     */
    private Map<String, Object> getHourlyFodder() {
        Map<String, Object> options = new HashMap<>();
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        Map<String, List<Integer>> hourMap = Maps.newLinkedHashMap();
        HOUR_GROUP.forEach(h -> hourMap.put(h, new ArrayList<>()));
        for (String day : days) {
            long startTimeOfDay = DateTimeKits.getStartTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            long endTimeOfDay = DateTimeKits.getEndTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            List<FodderQueryVoResponse> list = fodderService.groupBy(FodderQueryVoRequest.builder()
                    .groupType(GroupType.HOURS).startCreateTime(startTimeOfDay).endCreateTime(endTimeOfDay).build());
            ImmutableListMultimap<String, FodderQueryVoResponse> dateMap = Multimaps.index(list,
                    o -> TIME_MAP.get(o.getDate()));
            for (String hour : HOUR_GROUP) {
                // 每4小时计算一个时间段，这里是多条数据
                ImmutableList<FodderQueryVoResponse> records = dateMap.get(hour);
                // 每个时间段内的数据总和
                int sum = CollectionKits.nullToEmpty(records).stream().mapToInt(FodderQueryVoResponse::getCount)
                        .sum();
                hourMap.get(hour).add(sum);
            }
        }

        List<Map<String, Object>> bars = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : hourMap.entrySet()) {
            Map<String, Object> bar = new HashMap<>();
            bar.put("name", entry.getKey());
            bar.put("type", "bar");
            bar.put("stack", "total");
            bar.put("data", entry.getValue());
            bars.add(bar);
        }

        options.put("yAxisData", days);
        options.put("series", bars);
        options.put("title", "最近7天各个时间段饲料数据统计");
        return options;
    }

    /**
     * 最近一周饲料数据占比
     *
     * @return
     */
    private Map<String, Object> getWeeklyFodder() {
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        List<FodderQueryVoResponse> list = fodderService.groupBy(FodderQueryVoRequest.builder().groupType(GroupType.DAY)
                .startCreateTime(getTargetDayBeginTime(DAY_OF_WEEK_INTERVAL)).endCreateTime(System.currentTimeMillis())
                .build());
        ImmutableMap<String, FodderQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderQueryVoResponse::getDate);

        Map<String, Object> option = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (String day : days) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", day);
            map.put("value", Optional.ofNullable(dateMap.get(day)).map(FodderQueryVoResponse::getCount).orElse(0));
            data.add(map);
        }
        option.put("title", "最近" + DAY_OF_WEEK_INTERVAL + "天饲料占比");
        option.put("name", "饲料占比");
        option.put("data", data);
        return option;
    }

    /**
     * 最近30天的饲料折线图数据
     *
     * @return
     */
    private Map<String, Object> getDailyFodder() {
        List<String> days = getDays(DAY_INTERVAL);
        List<FodderQueryVoResponse> list = fodderService.groupBy(FodderQueryVoRequest.builder().groupType(GroupType.DAY)
                .startCreateTime(getTargetDayBeginTime(DAY_INTERVAL)).endCreateTime(System.currentTimeMillis())
                .build());
        ImmutableMap<String, FodderQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + DAY_INTERVAL + "天饲料量走势图");
        map.put("xAxisData", days);
        map.put("seriesData", days.stream().map(
                day -> Optional.ofNullable(dateMap.get(day)).map(FodderQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近12个月的饲料柱状图数据
     *
     * @return
     */
    private Map<String, Object> getMonthlyFodder() {
        List<String> months = getMonths(12);
        List<FodderQueryVoResponse> list = fodderService.groupBy(FodderQueryVoRequest.builder()
                .groupType(GroupType.MONTH).startCreateTime(getTargetMonthBeginTime(MONTH_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, FodderQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + MONTH_INTERVAL + "个月饲料量");
        map.put("xAxisData", months);
        map.put("seriesName", "饲料量");
        map.put("seriesData", months.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(FodderQueryVoResponse::getCount).orElse(0)));
        return map;
    }

    /**
     * 圈舍 每日数据走势图
     *
     * @return
     */
    private Map<String, Object> groupQueryHouse(Long startTime, Long endTime) {
        List<HouseQueryVoResponse> list = houseService.groupBy(HouseQueryVoRequest.builder().startCreateTime(startTime)
                .endCreateTime(endTime).groupType(GroupType.DAY).build());
        ImmutableMap<String, HouseQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                HouseQueryVoResponse::getDate);
        List<String> days = getDays(startTime, endTime);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "圈舍量走势图");
        map.put("xAxisData", days);
        map.put("seriesName", "圈舍量");
        map.put("seriesData", days.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(HouseQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近一周的圈舍数据，并按时间段统计每个时间段（每4小时一段）的数据占比
     *
     * @return
     */
    private Map<String, Object> getHourlyHouse() {
        Map<String, Object> options = new HashMap<>();
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        Map<String, List<Integer>> hourMap = Maps.newLinkedHashMap();
        HOUR_GROUP.forEach(h -> hourMap.put(h, new ArrayList<>()));
        for (String day : days) {
            long startTimeOfDay = DateTimeKits.getStartTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            long endTimeOfDay = DateTimeKits.getEndTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            List<HouseQueryVoResponse> list = houseService.groupBy(HouseQueryVoRequest.builder()
                    .groupType(GroupType.HOURS).startCreateTime(startTimeOfDay).endCreateTime(endTimeOfDay).build());
            ImmutableListMultimap<String, HouseQueryVoResponse> dateMap = Multimaps.index(list,
                    o -> TIME_MAP.get(o.getDate()));
            for (String hour : HOUR_GROUP) {
                // 每4小时计算一个时间段，这里是多条数据
                ImmutableList<HouseQueryVoResponse> records = dateMap.get(hour);
                // 每个时间段内的数据总和
                int sum = CollectionKits.nullToEmpty(records).stream().mapToInt(HouseQueryVoResponse::getCount)
                        .sum();
                hourMap.get(hour).add(sum);
            }
        }

        List<Map<String, Object>> bars = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : hourMap.entrySet()) {
            Map<String, Object> bar = new HashMap<>();
            bar.put("name", entry.getKey());
            bar.put("type", "bar");
            bar.put("stack", "total");
            bar.put("data", entry.getValue());
            bars.add(bar);
        }

        options.put("yAxisData", days);
        options.put("series", bars);
        options.put("title", "最近7天各个时间段圈舍数据统计");
        return options;
    }

    /**
     * 最近一周圈舍数据占比
     *
     * @return
     */
    private Map<String, Object> getWeeklyHouse() {
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        List<HouseQueryVoResponse> list = houseService.groupBy(HouseQueryVoRequest.builder().groupType(GroupType.DAY)
                .startCreateTime(getTargetDayBeginTime(DAY_OF_WEEK_INTERVAL)).endCreateTime(System.currentTimeMillis())
                .build());
        ImmutableMap<String, HouseQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                HouseQueryVoResponse::getDate);

        Map<String, Object> option = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (String day : days) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", day);
            map.put("value", Optional.ofNullable(dateMap.get(day)).map(HouseQueryVoResponse::getCount).orElse(0));
            data.add(map);
        }
        option.put("title", "最近" + DAY_OF_WEEK_INTERVAL + "天圈舍占比");
        option.put("name", "圈舍占比");
        option.put("data", data);
        return option;
    }

    /**
     * 最近30天的圈舍折线图数据
     *
     * @return
     */
    private Map<String, Object> getDailyHouse() {
        List<String> days = getDays(DAY_INTERVAL);
        List<HouseQueryVoResponse> list = houseService.groupBy(HouseQueryVoRequest.builder().groupType(GroupType.DAY)
                .startCreateTime(getTargetDayBeginTime(DAY_INTERVAL)).endCreateTime(System.currentTimeMillis())
                .build());
        ImmutableMap<String, HouseQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                HouseQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + DAY_INTERVAL + "天圈舍量走势图");
        map.put("xAxisData", days);
        map.put("seriesData", days.stream().map(
                day -> Optional.ofNullable(dateMap.get(day)).map(HouseQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近12个月的圈舍柱状图数据
     *
     * @return
     */
    private Map<String, Object> getMonthlyHouse() {
        List<String> months = getMonths(12);
        List<HouseQueryVoResponse> list = houseService.groupBy(HouseQueryVoRequest.builder().groupType(GroupType.MONTH)
                .startCreateTime(getTargetMonthBeginTime(MONTH_INTERVAL)).endCreateTime(System.currentTimeMillis())
                .build());
        ImmutableMap<String, HouseQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                HouseQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + MONTH_INTERVAL + "个月圈舍量");
        map.put("xAxisData", months);
        map.put("seriesName", "圈舍量");
        map.put("seriesData", months.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(HouseQueryVoResponse::getCount).orElse(0)));
        return map;
    }

    /**
     * 饲料出入库 每日数据走势图
     *
     * @return
     */
    private Map<String, Object> groupQueryFodderRecord(Long startTime, Long endTime) {
        List<FodderRecordQueryVoResponse> list = fodderRecordService
                .groupBy(FodderRecordQueryVoRequest.builder().startCreateTime(startTime)
                        .endCreateTime(endTime).groupType(GroupType.DAY).build());
        ImmutableMap<String, FodderRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderRecordQueryVoResponse::getDate);
        List<String> days = getDays(startTime, endTime);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "饲料出入库量走势图");
        map.put("xAxisData", days);
        map.put("seriesName", "饲料出入库量");
        map.put("seriesData", days.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(FodderRecordQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近一周的饲料出入库数据，并按时间段统计每个时间段（每4小时一段）的数据占比
     *
     * @return
     */
    private Map<String, Object> getHourlyFodderRecord() {
        Map<String, Object> options = new HashMap<>();
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        Map<String, List<Integer>> hourMap = Maps.newLinkedHashMap();
        HOUR_GROUP.forEach(h -> hourMap.put(h, new ArrayList<>()));
        for (String day : days) {
            long startTimeOfDay = DateTimeKits.getStartTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            long endTimeOfDay = DateTimeKits.getEndTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            List<FodderRecordQueryVoResponse> list = fodderRecordService.groupBy(FodderRecordQueryVoRequest.builder()
                    .groupType(GroupType.HOURS).startCreateTime(startTimeOfDay).endCreateTime(endTimeOfDay).build());
            ImmutableListMultimap<String, FodderRecordQueryVoResponse> dateMap = Multimaps.index(list,
                    o -> TIME_MAP.get(o.getDate()));
            for (String hour : HOUR_GROUP) {
                // 每4小时计算一个时间段，这里是多条数据
                ImmutableList<FodderRecordQueryVoResponse> records = dateMap.get(hour);
                // 每个时间段内的数据总和
                int sum = CollectionKits.nullToEmpty(records).stream().mapToInt(FodderRecordQueryVoResponse::getCount)
                        .sum();
                hourMap.get(hour).add(sum);
            }
        }

        List<Map<String, Object>> bars = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : hourMap.entrySet()) {
            Map<String, Object> bar = new HashMap<>();
            bar.put("name", entry.getKey());
            bar.put("type", "bar");
            bar.put("stack", "total");
            bar.put("data", entry.getValue());
            bars.add(bar);
        }

        options.put("yAxisData", days);
        options.put("series", bars);
        options.put("title", "最近7天各个时间段饲料出入库数据统计");
        return options;
    }

    /**
     * 最近一周饲料出入库数据占比
     *
     * @return
     */
    private Map<String, Object> getWeeklyFodderRecord() {
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        List<FodderRecordQueryVoResponse> list = fodderRecordService.groupBy(FodderRecordQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_OF_WEEK_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, FodderRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderRecordQueryVoResponse::getDate);

        Map<String, Object> option = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (String day : days) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", day);
            map.put("value",
                    Optional.ofNullable(dateMap.get(day)).map(FodderRecordQueryVoResponse::getCount).orElse(0));
            data.add(map);
        }
        option.put("title", "最近" + DAY_OF_WEEK_INTERVAL + "天饲料出入库占比");
        option.put("name", "饲料出入库占比");
        option.put("data", data);
        return option;
    }

    /**
     * 最近30天的饲料出入库折线图数据
     *
     * @return
     */
    private Map<String, Object> getDailyFodderRecord() {
        List<String> days = getDays(DAY_INTERVAL);
        List<FodderRecordQueryVoResponse> list = fodderRecordService.groupBy(FodderRecordQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, FodderRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderRecordQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + DAY_INTERVAL + "天饲料出入库量走势图");
        map.put("xAxisData", days);
        map.put("seriesData", days.stream().map(
                day -> Optional.ofNullable(dateMap.get(day)).map(FodderRecordQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近12个月的饲料出入库柱状图数据
     *
     * @return
     */
    private Map<String, Object> getMonthlyFodderRecord() {
        List<String> months = getMonths(12);
        List<FodderRecordQueryVoResponse> list = fodderRecordService.groupBy(FodderRecordQueryVoRequest.builder()
                .groupType(GroupType.MONTH).startCreateTime(getTargetMonthBeginTime(MONTH_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, FodderRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                FodderRecordQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + MONTH_INTERVAL + "个月饲料出入库量");
        map.put("xAxisData", months);
        map.put("seriesName", "饲料出入库量");
        map.put("seriesData", months.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(FodderRecordQueryVoResponse::getCount).orElse(0)));
        return map;
    }

    /**
     * 疫苗接种 每日数据走势图
     *
     * @return
     */
    private Map<String, Object> groupQueryVaccineRecord(Long startTime, Long endTime) {
        List<VaccineRecordQueryVoResponse> list = vaccineRecordService
                .groupBy(VaccineRecordQueryVoRequest.builder().startCreateTime(startTime)
                        .endCreateTime(endTime).groupType(GroupType.DAY).build());
        ImmutableMap<String, VaccineRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                VaccineRecordQueryVoResponse::getDate);
        List<String> days = getDays(startTime, endTime);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "疫苗接种量走势图");
        map.put("xAxisData", days);
        map.put("seriesName", "疫苗接种量");
        map.put("seriesData", days.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(VaccineRecordQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近一周的疫苗接种数据，并按时间段统计每个时间段（每4小时一段）的数据占比
     *
     * @return
     */
    private Map<String, Object> getHourlyVaccineRecord() {
        Map<String, Object> options = new HashMap<>();
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        Map<String, List<Integer>> hourMap = Maps.newLinkedHashMap();
        HOUR_GROUP.forEach(h -> hourMap.put(h, new ArrayList<>()));
        for (String day : days) {
            long startTimeOfDay = DateTimeKits.getStartTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            long endTimeOfDay = DateTimeKits.getEndTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            List<VaccineRecordQueryVoResponse> list = vaccineRecordService.groupBy(VaccineRecordQueryVoRequest.builder()
                    .groupType(GroupType.HOURS).startCreateTime(startTimeOfDay).endCreateTime(endTimeOfDay).build());
            ImmutableListMultimap<String, VaccineRecordQueryVoResponse> dateMap = Multimaps.index(list,
                    o -> TIME_MAP.get(o.getDate()));
            for (String hour : HOUR_GROUP) {
                // 每4小时计算一个时间段，这里是多条数据
                ImmutableList<VaccineRecordQueryVoResponse> records = dateMap.get(hour);
                // 每个时间段内的数据总和
                int sum = CollectionKits.nullToEmpty(records).stream().mapToInt(VaccineRecordQueryVoResponse::getCount)
                        .sum();
                hourMap.get(hour).add(sum);
            }
        }

        List<Map<String, Object>> bars = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : hourMap.entrySet()) {
            Map<String, Object> bar = new HashMap<>();
            bar.put("name", entry.getKey());
            bar.put("type", "bar");
            bar.put("stack", "total");
            bar.put("data", entry.getValue());
            bars.add(bar);
        }

        options.put("yAxisData", days);
        options.put("series", bars);
        options.put("title", "最近7天各个时间段疫苗接种数据统计");
        return options;
    }

    /**
     * 最近一周疫苗接种数据占比
     *
     * @return
     */
    private Map<String, Object> getWeeklyVaccineRecord() {
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        List<VaccineRecordQueryVoResponse> list = vaccineRecordService.groupBy(VaccineRecordQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_OF_WEEK_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, VaccineRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                VaccineRecordQueryVoResponse::getDate);

        Map<String, Object> option = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (String day : days) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", day);
            map.put("value",
                    Optional.ofNullable(dateMap.get(day)).map(VaccineRecordQueryVoResponse::getCount).orElse(0));
            data.add(map);
        }
        option.put("title", "最近" + DAY_OF_WEEK_INTERVAL + "天疫苗接种占比");
        option.put("name", "疫苗接种占比");
        option.put("data", data);
        return option;
    }

    /**
     * 最近30天的疫苗接种折线图数据
     *
     * @return
     */
    private Map<String, Object> getDailyVaccineRecord() {
        List<String> days = getDays(DAY_INTERVAL);
        List<VaccineRecordQueryVoResponse> list = vaccineRecordService.groupBy(VaccineRecordQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, VaccineRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                VaccineRecordQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + DAY_INTERVAL + "天疫苗接种量走势图");
        map.put("xAxisData", days);
        map.put("seriesData", days.stream().map(
                day -> Optional.ofNullable(dateMap.get(day)).map(VaccineRecordQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近12个月的疫苗接种柱状图数据
     *
     * @return
     */
    private Map<String, Object> getMonthlyVaccineRecord() {
        List<String> months = getMonths(12);
        List<VaccineRecordQueryVoResponse> list = vaccineRecordService.groupBy(VaccineRecordQueryVoRequest.builder()
                .groupType(GroupType.MONTH).startCreateTime(getTargetMonthBeginTime(MONTH_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, VaccineRecordQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                VaccineRecordQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + MONTH_INTERVAL + "个月疫苗接种量");
        map.put("xAxisData", months);
        map.put("seriesName", "疫苗接种量");
        map.put("seriesData", months.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(VaccineRecordQueryVoResponse::getCount)
                        .orElse(0)));
        return map;
    }

    /**
     * 牲畜分类 每日数据走势图
     *
     * @return
     */
    private Map<String, Object> groupQueryClassify(Long startTime, Long endTime) {
        List<ClassifyQueryVoResponse> list = classifyService
                .groupBy(ClassifyQueryVoRequest.builder().startCreateTime(startTime)
                        .endCreateTime(endTime).groupType(GroupType.DAY).build());
        ImmutableMap<String, ClassifyQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                ClassifyQueryVoResponse::getDate);
        List<String> days = getDays(startTime, endTime);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "牲畜分类量走势图");
        map.put("xAxisData", days);
        map.put("seriesName", "牲畜分类量");
        map.put("seriesData", days.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(ClassifyQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近一周的牲畜分类数据，并按时间段统计每个时间段（每4小时一段）的数据占比
     *
     * @return
     */
    private Map<String, Object> getHourlyClassify() {
        Map<String, Object> options = new HashMap<>();
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        Map<String, List<Integer>> hourMap = Maps.newLinkedHashMap();
        HOUR_GROUP.forEach(h -> hourMap.put(h, new ArrayList<>()));
        for (String day : days) {
            long startTimeOfDay = DateTimeKits.getStartTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            long endTimeOfDay = DateTimeKits.getEndTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            List<ClassifyQueryVoResponse> list = classifyService.groupBy(ClassifyQueryVoRequest.builder()
                    .groupType(GroupType.HOURS).startCreateTime(startTimeOfDay).endCreateTime(endTimeOfDay).build());
            ImmutableListMultimap<String, ClassifyQueryVoResponse> dateMap = Multimaps.index(list,
                    o -> TIME_MAP.get(o.getDate()));
            for (String hour : HOUR_GROUP) {
                // 每4小时计算一个时间段，这里是多条数据
                ImmutableList<ClassifyQueryVoResponse> records = dateMap.get(hour);
                // 每个时间段内的数据总和
                int sum = CollectionKits.nullToEmpty(records).stream().mapToInt(ClassifyQueryVoResponse::getCount)
                        .sum();
                hourMap.get(hour).add(sum);
            }
        }

        List<Map<String, Object>> bars = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : hourMap.entrySet()) {
            Map<String, Object> bar = new HashMap<>();
            bar.put("name", entry.getKey());
            bar.put("type", "bar");
            bar.put("stack", "total");
            bar.put("data", entry.getValue());
            bars.add(bar);
        }

        options.put("yAxisData", days);
        options.put("series", bars);
        options.put("title", "最近7天各个时间段牲畜分类数据统计");
        return options;
    }

    /**
     * 最近一周牲畜分类数据占比
     *
     * @return
     */
    private Map<String, Object> getWeeklyClassify() {
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        List<ClassifyQueryVoResponse> list = classifyService.groupBy(ClassifyQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_OF_WEEK_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, ClassifyQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                ClassifyQueryVoResponse::getDate);

        Map<String, Object> option = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (String day : days) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", day);
            map.put("value", Optional.ofNullable(dateMap.get(day)).map(ClassifyQueryVoResponse::getCount).orElse(0));
            data.add(map);
        }
        option.put("title", "最近" + DAY_OF_WEEK_INTERVAL + "天牲畜分类占比");
        option.put("name", "牲畜分类占比");
        option.put("data", data);
        return option;
    }

    /**
     * 最近30天的牲畜分类折线图数据
     *
     * @return
     */
    private Map<String, Object> getDailyClassify() {
        List<String> days = getDays(DAY_INTERVAL);
        List<ClassifyQueryVoResponse> list = classifyService.groupBy(ClassifyQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, ClassifyQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                ClassifyQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + DAY_INTERVAL + "天牲畜分类量走势图");
        map.put("xAxisData", days);
        map.put("seriesData", days.stream().map(
                day -> Optional.ofNullable(dateMap.get(day)).map(ClassifyQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近12个月的牲畜分类柱状图数据
     *
     * @return
     */
    private Map<String, Object> getMonthlyClassify() {
        List<String> months = getMonths(12);
        List<ClassifyQueryVoResponse> list = classifyService.groupBy(ClassifyQueryVoRequest.builder()
                .groupType(GroupType.MONTH).startCreateTime(getTargetMonthBeginTime(MONTH_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, ClassifyQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                ClassifyQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + MONTH_INTERVAL + "个月牲畜分类量");
        map.put("xAxisData", months);
        map.put("seriesName", "牲畜分类量");
        map.put("seriesData", months.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(ClassifyQueryVoResponse::getCount).orElse(0)));
        return map;
    }

    /**
     * 牲畜档案 每日数据走势图
     *
     * @return
     */
    private Map<String, Object> groupQueryAnimals(Long startTime, Long endTime) {
        List<AnimalsQueryVoResponse> list = animalsService
                .groupBy(AnimalsQueryVoRequest.builder().startCreateTime(startTime)
                        .endCreateTime(endTime).groupType(GroupType.DAY).build());
        ImmutableMap<String, AnimalsQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                AnimalsQueryVoResponse::getDate);
        List<String> days = getDays(startTime, endTime);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "牲畜档案量走势图");
        map.put("xAxisData", days);
        map.put("seriesName", "牲畜档案量");
        map.put("seriesData", days.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(AnimalsQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近一周的牲畜档案数据，并按时间段统计每个时间段（每4小时一段）的数据占比
     *
     * @return
     */
    private Map<String, Object> getHourlyAnimals() {
        Map<String, Object> options = new HashMap<>();
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        Map<String, List<Integer>> hourMap = Maps.newLinkedHashMap();
        HOUR_GROUP.forEach(h -> hourMap.put(h, new ArrayList<>()));
        for (String day : days) {
            long startTimeOfDay = DateTimeKits.getStartTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            long endTimeOfDay = DateTimeKits.getEndTimeOfDay(DateTimeKits.parse(day, YYYY_MM_DD));
            List<AnimalsQueryVoResponse> list = animalsService.groupBy(AnimalsQueryVoRequest.builder()
                    .groupType(GroupType.HOURS).startCreateTime(startTimeOfDay).endCreateTime(endTimeOfDay).build());
            ImmutableListMultimap<String, AnimalsQueryVoResponse> dateMap = Multimaps.index(list,
                    o -> TIME_MAP.get(o.getDate()));
            for (String hour : HOUR_GROUP) {
                // 每4小时计算一个时间段，这里是多条数据
                ImmutableList<AnimalsQueryVoResponse> records = dateMap.get(hour);
                // 每个时间段内的数据总和
                int sum = CollectionKits.nullToEmpty(records).stream().mapToInt(AnimalsQueryVoResponse::getCount)
                        .sum();
                hourMap.get(hour).add(sum);
            }
        }

        List<Map<String, Object>> bars = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : hourMap.entrySet()) {
            Map<String, Object> bar = new HashMap<>();
            bar.put("name", entry.getKey());
            bar.put("type", "bar");
            bar.put("stack", "total");
            bar.put("data", entry.getValue());
            bars.add(bar);
        }

        options.put("yAxisData", days);
        options.put("series", bars);
        options.put("title", "最近7天各个时间段牲畜档案数据统计");
        return options;
    }

    /**
     * 最近一周牲畜档案数据占比
     *
     * @return
     */
    private Map<String, Object> getWeeklyAnimals() {
        List<String> days = getDays(DAY_OF_WEEK_INTERVAL);
        List<AnimalsQueryVoResponse> list = animalsService.groupBy(AnimalsQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_OF_WEEK_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, AnimalsQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                AnimalsQueryVoResponse::getDate);

        Map<String, Object> option = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        for (String day : days) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", day);
            map.put("value", Optional.ofNullable(dateMap.get(day)).map(AnimalsQueryVoResponse::getCount).orElse(0));
            data.add(map);
        }
        option.put("title", "最近" + DAY_OF_WEEK_INTERVAL + "天牲畜档案占比");
        option.put("name", "牲畜档案占比");
        option.put("data", data);
        return option;
    }

    /**
     * 最近30天的牲畜档案折线图数据
     *
     * @return
     */
    private Map<String, Object> getDailyAnimals() {
        List<String> days = getDays(DAY_INTERVAL);
        List<AnimalsQueryVoResponse> list = animalsService.groupBy(AnimalsQueryVoRequest.builder()
                .groupType(GroupType.DAY).startCreateTime(getTargetDayBeginTime(DAY_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, AnimalsQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                AnimalsQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + DAY_INTERVAL + "天牲畜档案量走势图");
        map.put("xAxisData", days);
        map.put("seriesData", days.stream().map(
                day -> Optional.ofNullable(dateMap.get(day)).map(AnimalsQueryVoResponse::getCount).orElse(0))
                .collect(Collectors.toList()));
        return map;
    }

    /**
     * 最近12个月的牲畜档案柱状图数据
     *
     * @return
     */
    private Map<String, Object> getMonthlyAnimals() {
        List<String> months = getMonths(12);
        List<AnimalsQueryVoResponse> list = animalsService.groupBy(AnimalsQueryVoRequest.builder()
                .groupType(GroupType.MONTH).startCreateTime(getTargetMonthBeginTime(MONTH_INTERVAL))
                .endCreateTime(System.currentTimeMillis()).build());
        ImmutableMap<String, AnimalsQueryVoResponse> dateMap = Maps.uniqueIndex(list,
                AnimalsQueryVoResponse::getDate);

        Map<String, Object> map = new HashMap<>();
        map.put("title", "最近" + MONTH_INTERVAL + "个月牲畜档案量");
        map.put("xAxisData", months);
        map.put("seriesName", "牲畜档案量");
        map.put("seriesData", months.stream().map(
                month -> Optional.ofNullable(dateMap.get(month)).map(AnimalsQueryVoResponse::getCount).orElse(0)));
        return map;
    }

    @GetMapping("/weightAlerts")
    @ApiOperation(value = "体重变化预警接口")
    public Result<List<Map<String, Object>>> weightAlerts() {
        List<Map<String, Object>> alerts = new ArrayList<>();
        
        // 获取所有牲畜
        List<AnimalsQueryVoResponse> animals = animalsService.queryList(
                AnimalsQueryVoRequest.builder().pageNum(1).pageSize(1000).build());
        
        for (AnimalsQueryVoResponse animal : animals) {
            // 获取该牲畜最近两条体重记录
            List<WeightRecordDo> records = weightRecordService.queryRecentByAnimalsId(animal.getId(), 2);
            
            if (records.size() >= 2) {
                WeightRecordDo latest = records.get(0);
                WeightRecordDo previous = records.get(1);
                
                // 计算体重变化
                double weightChange = Math.abs(latest.getWeight() - previous.getWeight());
                // 从配置表获取告警阈值
                Double threshold = growthStageConfigService.getAlertThresholdByStageCode(animal.getGrowthStage());
                
                // 如果体重变化超过阈值，生成预警
                if (weightChange > threshold) {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("animalId", animal.getId());
                    alert.put("animalName", animal.getName());
                    alert.put("genCode", animal.getGenCode());
                    alert.put("growthStage", animal.getGrowthStageMsg());
                    alert.put("currentWeight", latest.getWeight());
                    alert.put("previousWeight", previous.getWeight());
                    alert.put("weightChange", weightChange);
                    alert.put("threshold", threshold);
                    alert.put("alertType", latest.getWeight() > previous.getWeight() ? "体重增长过快" : "体重下降过快");
                    alert.put("recordTime", DateTimeKits.format(latest.getRecordTime(), DateTimeKits.YYYY_MM_DD_HH_MM_SS));
                    alerts.add(alert);
                }
            }
        }
        
        return Result.ok(alerts);
    }

}
