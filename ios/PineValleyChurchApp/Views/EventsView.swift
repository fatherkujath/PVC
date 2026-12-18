import SwiftUI

struct EventsView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel
    @State private var selectedDate: Date = Date()
    @State private var displayedMonth: Date = Date()
    @State private var selectedCategory: EventCategory?
    @State private var viewMode: EventViewMode = .calendar

    private var calendar: Calendar { Calendar.current }

    private var allEvents: [ChurchEvent] { viewModel.events }

    private var eventsForSelectedDate: [ChurchEvent] {
        let filtered = selectedCategory == nil ? allEvents : allEvents.filter { $0.category == selectedCategory }
        return filtered.filter { calendar.isDate($0.date, inSameDayAs: selectedDate) }
    }

    private var upcomingEvents: [ChurchEvent] {
        let now = calendar.startOfDay(for: Date())
        let filtered = selectedCategory == nil ? allEvents : allEvents.filter { $0.category == selectedCategory }
        return filtered
            .filter { $0.date >= now }
            .sorted { $0.date < $1.date }
    }

    private var datesWithEvents: Set<String> {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return Set(allEvents.map { formatter.string(from: $0.date) })
    }

    var body: some View {
        VStack(spacing: 0) {
            viewModePicker

            ScrollView {
                VStack(spacing: 16) {
                    if viewMode == .calendar {
                        calendarSection
                        categoryFilter
                        eventsForDateSection
                    } else {
                        categoryFilter
                        allUpcomingSection
                    }
                }
                .padding(.bottom, 32)
            }
        }
        .refreshable {
            await viewModel.fetchEvents()
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Events")
        .navigationBarTitleDisplayMode(.large)
    }

    private var viewModePicker: some View {
        Picker("View", selection: $viewMode) {
            Label("Calendar", systemImage: "calendar")
                .tag(EventViewMode.calendar)
            Label("Upcoming", systemImage: "list.bullet")
                .tag(EventViewMode.list)
        }
        .pickerStyle(.segmented)
        .padding(.horizontal, 20)
        .padding(.vertical, 10)
        .background(Color(.systemGroupedBackground))
    }

    // MARK: - Calendar

    private var calendarSection: some View {
        VStack(spacing: 0) {
            monthHeader
            weekdayHeader
            calendarGrid
        }
        .padding(.horizontal, 20)
    }

    private var monthHeader: some View {
        HStack {
            Button {
                withAnimation(.snappy) { changeMonth(by: -1) }
            } label: {
                Image(systemName: "chevron.left")
                    .font(.body.weight(.semibold))
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 36, height: 36)
            }

            Spacer()

            Text(displayedMonth, format: .dateTime.month(.wide).year())
                .font(.headline)

            Spacer()

            Button {
                withAnimation(.snappy) { changeMonth(by: 1) }
            } label: {
                Image(systemName: "chevron.right")
                    .font(.body.weight(.semibold))
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 36, height: 36)
            }
        }
        .padding(.vertical, 8)
    }

    private var weekdayHeader: some View {
        let symbols = calendar.veryShortWeekdaySymbols
        return HStack(spacing: 0) {
            ForEach(symbols, id: \.self) { symbol in
                Text(symbol)
                    .font(.caption2.weight(.semibold))
                    .foregroundStyle(.secondary)
                    .frame(maxWidth: .infinity)
            }
        }
        .padding(.bottom, 6)
    }

    private var calendarGrid: some View {
        let days = calendarDays()
        let columns = Array(repeating: GridItem(.flexible(), spacing: 0), count: 7)

        return LazyVGrid(columns: columns, spacing: 4) {
            ForEach(days, id: \.id) { day in
                calendarDayCell(day)
            }
        }
        .padding(.bottom, 8)
    }

    private func calendarDayCell(_ day: CalendarDay) -> some View {
        let isSelected = day.date != nil && calendar.isDate(day.date!, inSameDayAs: selectedDate)
        let isToday = day.date != nil && calendar.isDateInToday(day.date!)
        let hasEvent = day.date != nil && dateHasEvent(day.date!)

        return Button {
            if let date = day.date {
                withAnimation(.snappy(duration: 0.2)) {
                    selectedDate = date
                }
            }
        } label: {
            VStack(spacing: 3) {
                if let date = day.date {
                    Text("\(calendar.component(.day, from: date))")
                        .font(.subheadline.weight(isToday ? .bold : .regular))
                        .foregroundStyle(isSelected ? AnyShapeStyle(.white) : day.isCurrentMonth ? AnyShapeStyle(.primary) : AnyShapeStyle(.quaternary))
                } else {
                    Text("")
                        .font(.subheadline)
                }

                Circle()
                    .fill(hasEvent && !isSelected ? Theme.pineLight : .clear)
                    .frame(width: 5, height: 5)
            }
            .frame(maxWidth: .infinity)
            .frame(height: 40)
            .background(
                isSelected ? Theme.pineLight :
                isToday ? Theme.pineLight.opacity(0.1) : .clear,
                in: .rect(cornerRadius: 10)
            )
        }
        .disabled(day.date == nil)
    }

    // MARK: - Category Filter

    private var categoryFilter: some View {
        ScrollView(.horizontal) {
            HStack(spacing: 10) {
                FilterChip(title: "All", isSelected: selectedCategory == nil) {
                    withAnimation(.snappy) { selectedCategory = nil }
                }
                ForEach(EventCategory.allCases, id: \.self) { category in
                    FilterChip(title: category.rawValue, isSelected: selectedCategory == category) {
                        withAnimation(.snappy) { selectedCategory = category }
                    }
                }
            }
        }
        .contentMargins(.horizontal, 20)
        .scrollIndicators(.hidden)
    }

    // MARK: - Events for Selected Date

    private var eventsForDateSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(selectedDate, format: .dateTime.weekday(.wide).month(.wide).day())
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.secondary)
                Spacer()
                if calendar.isDateInToday(selectedDate) {
                    Text("Today")
                        .font(.caption.weight(.bold))
                        .foregroundStyle(Theme.pineLight)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 4)
                        .background(Theme.pineLight.opacity(0.12))
                        .clipShape(Capsule())
                }
            }
            .padding(.horizontal, 20)

            if viewModel.isLoadingEvents && allEvents.isEmpty {
                HStack {
                    Spacer()
                    ProgressView()
                        .padding(.vertical, 32)
                    Spacer()
                }
            } else if eventsForSelectedDate.isEmpty {
                emptyDateView
            } else {
                LazyVStack(spacing: 12) {
                    ForEach(eventsForSelectedDate) { event in
                        NavigationLink(value: event) {
                            EventCalendarRow(event: event)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 20)
            }
        }
    }

    private var emptyDateView: some View {
        VStack(spacing: 10) {
            Image(systemName: "calendar.badge.clock")
                .font(.system(size: 32))
                .foregroundStyle(.tertiary)
            Text("No events on this day")
                .font(.subheadline)
                .foregroundStyle(.secondary)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 32)
    }

    // MARK: - All Upcoming

    private var allUpcomingSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            if viewModel.isLoadingEvents && allEvents.isEmpty {
                HStack {
                    Spacer()
                    ProgressView()
                        .padding(.vertical, 40)
                    Spacer()
                }
            } else if upcomingEvents.isEmpty {
                VStack(spacing: 10) {
                    Image(systemName: "calendar.badge.exclamationmark")
                        .font(.system(size: 32))
                        .foregroundStyle(.tertiary)
                    Text("No upcoming events")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 40)
            } else {
                LazyVStack(spacing: 12) {
                    ForEach(upcomingEvents) { event in
                        NavigationLink(value: event) {
                            EventCalendarRow(event: event)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 20)
            }
        }
    }

    // MARK: - Calendar Helpers

    private func changeMonth(by value: Int) {
        if let newMonth = calendar.date(byAdding: .month, value: value, to: displayedMonth) {
            displayedMonth = newMonth
        }
    }

    private func dateHasEvent(_ date: Date) -> Bool {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return datesWithEvents.contains(formatter.string(from: date))
    }

    private func calendarDays() -> [CalendarDay] {
        guard let monthRange = calendar.range(of: .day, in: .month, for: displayedMonth),
              let firstOfMonth = calendar.date(from: calendar.dateComponents([.year, .month], from: displayedMonth))
        else { return [] }

        let firstWeekday = calendar.component(.weekday, from: firstOfMonth)
        let leadingBlanks = firstWeekday - calendar.firstWeekday
        let adjustedLeading = leadingBlanks < 0 ? leadingBlanks + 7 : leadingBlanks

        var days: [CalendarDay] = []

        for _ in 0..<adjustedLeading {
            days.append(CalendarDay(id: UUID().uuidString, date: nil, isCurrentMonth: false))
        }

        for day in monthRange {
            if let date = calendar.date(byAdding: .day, value: day - 1, to: firstOfMonth) {
                days.append(CalendarDay(id: "\(day)", date: date, isCurrentMonth: true))
            }
        }

        let trailing = (7 - days.count % 7) % 7
        for _ in 0..<trailing {
            days.append(CalendarDay(id: UUID().uuidString, date: nil, isCurrentMonth: false))
        }

        return days
    }
}

nonisolated struct CalendarDay {
    let id: String
    let date: Date?
    let isCurrentMonth: Bool
}

nonisolated enum EventViewMode: String, CaseIterable {
    case calendar = "Calendar"
    case list = "Upcoming"
}

struct FilterChip: View {
    let title: String
    let isSelected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.subheadline.weight(.medium))
                .foregroundStyle(isSelected ? .white : .primary)
                .padding(.horizontal, 16)
                .padding(.vertical, 8)
                .background(isSelected ? Theme.pineLight : Color(.secondarySystemBackground))
                .clipShape(Capsule())
        }
    }
}

struct EventCalendarRow: View {
    let event: ChurchEvent

    var body: some View {
        HStack(spacing: 14) {
            VStack(spacing: 2) {
                Text(event.date, format: .dateTime.month(.abbreviated))
                    .font(.caption2.weight(.bold))
                    .foregroundStyle(Theme.pineLight)
                    .textCase(.uppercase)
                Text(event.date, format: .dateTime.day())
                    .font(.title2.bold())
                    .foregroundStyle(.primary)
            }
            .frame(width: 52, height: 52)
            .background(Theme.pineLight.opacity(0.1))
            .clipShape(.rect(cornerRadius: 10))

            VStack(alignment: .leading, spacing: 4) {
                Text(event.title)
                    .font(.headline)
                    .foregroundStyle(.primary)
                    .lineLimit(1)

                HStack(spacing: 12) {
                    Label {
                        Text(event.date, format: .dateTime.hour().minute())
                    } icon: {
                        Image(systemName: "clock")
                    }
                    .font(.caption)
                    .foregroundStyle(.secondary)

                    Text(event.category.rawValue)
                        .font(.caption2.weight(.semibold))
                        .foregroundStyle(Theme.pineLight)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 2)
                        .background(Theme.pineLight.opacity(0.1))
                        .clipShape(Capsule())
                }

                Text(event.location)
                    .font(.caption)
                    .foregroundStyle(.tertiary)
                    .lineLimit(1)
            }

            Spacer()

            Image(systemName: "chevron.right")
                .font(.caption.weight(.semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(14)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }
}
