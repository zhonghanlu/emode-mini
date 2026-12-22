package com.mini.common.utils.date;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.str.DayWeekMonth;
import com.mini.common.exception.service.EModeServiceException;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhl
 * @create 2024/12/26 15:46
 * @desc 时间工具类
 */
public class DateUtil {

    private DateUtil() {
    }

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static final String START = "start";

    public static final String END = "end";

    /**
     * 根据入参时间，取出所有周几
     */
    public static List<DayOfWeek> getWeekdaysBetween(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        List<DayOfWeek> weekdays = new ArrayList<>();
        LocalDateTime currentDateTime = startDateTime;

        while (!currentDateTime.isAfter(endDateTime)) {
            weekdays.add(currentDateTime.getDayOfWeek());
            currentDateTime = currentDateTime.plusDays(1);
        }

        return weekdays;
    }

    /**
     * 根据入参时间，取出所有周几
     */
    public static List<LocalDate> getDatesBetween(LocalDateTime startDate, LocalDateTime endDate) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate currentDate = startDate.toLocalDate();

        while (!currentDate.isAfter(ChronoLocalDate.from(endDate))) {
            dates.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        return dates;
    }

    /**
     * 根据入参时间，取出周的开始与结束时间
     */
    public static List<Map<String, LocalDate>> getWeeksBetween(LocalDate startDate, LocalDate endDate) {
        List<Map<String, LocalDate>> weeks = new ArrayList<>();
        WeekFields weekFields = WeekFields.ISO;

        // 调整开始时间为当周周一
        LocalDate startOfWeek = startDate.with(weekFields.dayOfWeek(), 1);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        while (!startOfWeek.isAfter(endDate)) {
            Map<String, LocalDate> week = new HashMap<>();
            week.put(START, startOfWeek);
            week.put(END, endOfWeek.isAfter(endDate) ? endDate : endOfWeek);
            weeks.add(week);

            startOfWeek = endOfWeek.plusDays(1);
            endOfWeek = startOfWeek.plusDays(6);
        }

        return weeks;
    }


    /**
     * 根据入参时间，取出月的开始与结束时间
     */
    public static List<Map<String, LocalDate>> getMonthsBetween(LocalDate startDate, LocalDate endDate) {
        List<Map<String, LocalDate>> months = new ArrayList<>();

        YearMonth startYearMonth = YearMonth.from(startDate);
        YearMonth endYearMonth = YearMonth.from(endDate);

        YearMonth current = startYearMonth;

        while (!current.isAfter(endYearMonth)) {
            LocalDate startOfMonth = current.atDay(1);
            LocalDate endOfMonth = current.atEndOfMonth();

            // 如果结束日期在当前月中，则取较小值
            if (endOfMonth.isAfter(endDate)) {
                endOfMonth = endDate;
            }

            Map<String, LocalDate> month = new HashMap<>();
            month.put(START, startOfMonth);
            month.put(END, endOfMonth);
            months.add(month);

            current = current.plusMonths(1);
        }

        return months;
    }

    /**
     * 根据入参时间，取出天开始与结束时间
     */
    public static List<Map<String, LocalDate>> getDaysBetween(LocalDate startDate, LocalDate endDate) {
        List<Map<String, LocalDate>> betweenDateList = new ArrayList<>();

        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            Map<String, LocalDate> day = new HashMap<>();
            day.put(START, currentDate);
            day.put(END, currentDate);
            betweenDateList.add(day);

            currentDate = currentDate.plusDays(1);
        }

        return betweenDateList;
    }


    /**
     * 获取时间段
     */
    @NotNull
    public static List<Map<String, LocalDate>> getBetweenDateList(LocalDateTime startTime, LocalDateTime endTime, DayWeekMonth weekOrMonth) {
        List<Map<String, LocalDate>> betweenDateList;

        switch (weekOrMonth) {
            case WEEK:
                betweenDateList = DateUtil.getWeeksBetween(startTime.toLocalDate(), endTime.toLocalDate());
                break;
            case MONTH:
                betweenDateList = DateUtil.getMonthsBetween(startTime.toLocalDate(), endTime.toLocalDate());
                break;
            case DAY:
                betweenDateList = DateUtil.getDaysBetween(startTime.toLocalDate(),endTime.toLocalDate());
                break;
            default:
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "未知纬度入参");
        }
        return betweenDateList;
    }
}
