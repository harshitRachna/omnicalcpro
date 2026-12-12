import SwiftUI

enum Operation {
    case add, subtract, multiply, divide, power
}

enum ButtonType {
    case function, operatorType, number, scientific, memory
}

struct CalculationHistoryItem: Identifiable, Hashable {
    let id = UUID()
    let expression: String
    let result: String
}

struct ContentView: View {
    @Environment(\.horizontalSizeClass) var horizontalSizeClass

    // State variables
    @State private var displayValue: String = "0"
    @State private var expressionText: String = ""
    @State private var accumulator: Double? = nil
    @State private var pendingOperation: Operation? = nil
    @State private var isEnteringNewNumber: Bool = true
    @State private var showClear: Bool = false
    @State private var lastOperation: Operation? = nil
    @State private var lastOperand: Double? = nil
    @State private var isError: Bool = false
    @State private var isRadMode: Bool = true
    @State private var isSecondFunction: Bool = false
    @State private var memoryValue: Double = 0.0

    // History Tape
    @State private var history: [CalculationHistoryItem] = []
    @State private var showHistorySidebar: Bool = false

    private let formatter: NumberFormatter = {
        let fmt = NumberFormatter()
        fmt.numberStyle = .decimal
        fmt.maximumFractionDigits = 8
        return fmt
    }()

    private var isPad: Bool {
        horizontalSizeClass == .regular
    }

    var body: some View {
        GeometryReader { geometry in
            ZStack {
                Color.black.edgesIgnoringSafeArea(.all)

                HStack(spacing: 0) {
                    // History Sidebar Drawer (iPad wide view)
                    if isPad && showHistorySidebar {
                        historySidebarView
                            .frame(width: min(geometry.size.width * 0.28, 300))
                            .transition(.move(edge: .leading))
                    }

                    // Main Calculator Screen
                    VStack(spacing: 0) {
                        // iPadOS 18 Header Bar
                        headerBarView

                        Spacer(minLength: 8)

                        // Expression & Main Result Display
                        displayAreaView
                            .padding(.horizontal, isPad ? 28 : 20)

                        Spacer(minLength: 12)

                        // Button Keypad (Full-Width Adaptive iPad 10-Col vs iPhone 4-Col)
                        if isPad {
                            iPadOS18KeypadView(geometry: geometry)
                                .padding(.horizontal, 20)
                                .padding(.bottom, 20)
                        } else {
                            iPhoneKeypadView(geometry: geometry)
                                .padding(.horizontal, 16)
                                .padding(.bottom, 16)
                        }
                    }
                }
            }
        }
    }

    // MARK: - Top Header Bar
    private var headerBarView: some View {
        HStack {
            if isPad {
                Button(action: {
                    withAnimation(.easeInOut(duration: 0.25)) {
                        showHistorySidebar.toggle()
                    }
                }) {
                    Image(systemName: "clock.arrow.circlepath")
                        .font(.system(size: 20, weight: .medium))
                        .foregroundColor(showHistorySidebar ? Color.orange : Color.white.opacity(0.8))
                        .padding(10)
                        .background(Color.white.opacity(0.12))
                        .clipShape(Circle())
                }

                HStack(spacing: 4) {
                    Text(isRadMode ? "Rad" : "Deg")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.white.opacity(0.7))
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(Color.white.opacity(0.12))
                        .cornerRadius(12)
                }
            }

            Spacer()

            if memoryValue != 0 {
                Text("M = \(formatNumber(memoryValue))")
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.orange)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .background(Color.orange.opacity(0.15))
                    .cornerRadius(10)
            }
        }
        .padding(.horizontal, isPad ? 28 : 20)
        .padding(.top, 12)
    }

    // MARK: - Display Area
    private var displayAreaView: some View {
        VStack(alignment: .trailing, spacing: 6) {
            if !expressionText.isEmpty {
                Text(expressionText)
                    .font(.system(size: isPad ? 24 : 18, weight: .regular))
                    .foregroundColor(Color.gray)
                    .lineLimit(1)
            }

            Text(displayValue)
                .foregroundColor(.white)
                .font(.system(size: fontSize(for: displayValue, isPad: isPad), weight: .light))
                .lineLimit(1)
                .minimumScaleFactor(0.3)
        }
        .frame(maxWidth: .infinity, alignment: .trailing)
        .contentShape(Rectangle())
        .gesture(
            DragGesture(minimumDistance: 20, coordinateSpace: .local)
                .onEnded { value in
                    if abs(value.translation.width) > 20 {
                        backspace()
                    }
                }
        )
    }

    // MARK: - History Sidebar (iPadOS 18 Feature)
    private var historySidebarView: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack {
                Text("History")
                    .font(.system(size: 22, weight: .bold))
                    .foregroundColor(.white)
                Spacer()
                if !history.isEmpty {
                    Button("Clear") {
                        history.removeAll()
                    }
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.orange)
                }
            }
            .padding(.top, 16)
            .padding(.horizontal, 16)

            Divider().background(Color.white.opacity(0.2))

            if history.isEmpty {
                VStack {
                    Spacer()
                    Text("No History Yet")
                        .font(.system(size: 16))
                        .foregroundColor(.gray)
                    Spacer()
                }
                .frame(maxWidth: .infinity)
            } else {
                ScrollView {
                    VStack(alignment: .trailing, spacing: 16) {
                        ForEach(history.reversed()) { item in
                            Button(action: {
                                displayValue = item.result
                                isEnteringNewNumber = true
                            }) {
                                VStack(alignment: .trailing, spacing: 4) {
                                    Text(item.expression)
                                        .font(.system(size: 14))
                                        .foregroundColor(.gray)
                                    Text(item.result)
                                        .font(.system(size: 22, weight: .semibold))
                                        .foregroundColor(.white)
                                }
                                .frame(maxWidth: .infinity, alignment: .trailing)
                                .padding(12)
                                .background(Color.white.opacity(0.08))
                                .cornerRadius(12)
                            }
                        }
                    }
                    .padding(.horizontal, 16)
                }
            }
        }
        .background(Color(red: 0.1, green: 0.1, blue: 0.1))
    }

    // MARK: - iPadOS 18 Full-Width 10-Column Keypad
    @ViewBuilder
    private func iPadOS18KeypadView(geometry: GeometryProxy) -> some View {
        let spacing: CGFloat = 12
        let rowCount: CGFloat = 5
        let totalVerticalSpacing = spacing * (rowCount - 1)
        let availableHeight = geometry.size.height * 0.62
        let calcHeight = max(64, min(100, (availableHeight - totalVerticalSpacing) / rowCount))

        VStack(spacing: spacing) {
            // Row 1: Scientific left, Main Keypad right
            HStack(spacing: spacing) {
                gridBtn("(", type: .scientific, height: calcHeight) { inputConstant(0) }
                gridBtn(")", type: .scientific, height: calcHeight) { inputConstant(0) }
                gridBtn("mc", type: .memory, height: calcHeight) { memoryValue = 0 }
                gridBtn("m+", type: .memory, height: calcHeight) { memoryValue += Double(displayValue.replacingOccurrences(of: ",", with: "")) ?? 0 }
                gridBtn("m-", type: .memory, height: calcHeight) { memoryValue -= Double(displayValue.replacingOccurrences(of: ",", with: "")) ?? 0 }

                gridBtn(showClear ? "C" : "AC", type: .function, height: calcHeight) { clear() }
                gridBtn("⁺/₋", type: .function, height: calcHeight) { toggleSign() }
                gridBtn("%", type: .function, height: calcHeight) { percentage() }
                gridBtn("÷", type: .operatorType, isActive: pendingOperation == .divide && isEnteringNewNumber, height: calcHeight) { setOperation(.divide) }
            }

            // Row 2
            HStack(spacing: spacing) {
                gridBtn("Rad/Deg", type: .scientific, isActive: isRadMode, height: calcHeight) { isRadMode.toggle() }
                gridBtn("x²", type: .scientific, height: calcHeight) { applyScientific { $0 * $0 } }
                gridBtn("x³", type: .scientific, height: calcHeight) { applyScientific { $0 * $0 * $0 } }
                gridBtn("xʸ", type: .scientific, height: calcHeight) { setOperation(.power) }
                gridBtn("eˣ", type: .scientific, height: calcHeight) { applyScientific { exp($0) } }

                gridBtn("7", type: .number, height: calcHeight) { inputDigit("7") }
                gridBtn("8", type: .number, height: calcHeight) { inputDigit("8") }
                gridBtn("9", type: .number, height: calcHeight) { inputDigit("9") }
                gridBtn("×", type: .operatorType, isActive: pendingOperation == .multiply && isEnteringNewNumber, height: calcHeight) { setOperation(.multiply) }
            }

            // Row 3
            HStack(spacing: spacing) {
                gridBtn("1/x", type: .scientific, height: calcHeight) { applyScientific { 1.0 / $0 } }
                gridBtn("√", type: .scientific, height: calcHeight) { applyScientific { sqrt($0) } }
                gridBtn("³√", type: .scientific, height: calcHeight) { applyScientific { cbrt($0) } }
                gridBtn("ln", type: .scientific, height: calcHeight) { applyScientific { log($0) } }
                gridBtn("log₁₀", type: .scientific, height: calcHeight) { applyScientific { log10($0) } }

                gridBtn("4", type: .number, height: calcHeight) { inputDigit("4") }
                gridBtn("5", type: .number, height: calcHeight) { inputDigit("5") }
                gridBtn("6", type: .number, height: calcHeight) { inputDigit("6") }
                gridBtn("−", type: .operatorType, isActive: pendingOperation == .subtract && isEnteringNewNumber, height: calcHeight) { setOperation(.subtract) }
            }

            // Row 4
            HStack(spacing: spacing) {
                gridBtn("sin", type: .scientific, height: calcHeight) { applyScientific { sin(toRad($0)) } }
                gridBtn("cos", type: .scientific, height: calcHeight) { applyScientific { cos(toRad($0)) } }
                gridBtn("tan", type: .scientific, height: calcHeight) { applyScientific { tan(toRad($0)) } }
                gridBtn("e", type: .scientific, height: calcHeight) { inputConstant(M_E) }
                gridBtn("EE", type: .scientific, height: calcHeight) { inputConstant(0) }

                gridBtn("1", type: .number, height: calcHeight) { inputDigit("1") }
                gridBtn("2", type: .number, height: calcHeight) { inputDigit("2") }
                gridBtn("3", type: .number, height: calcHeight) { inputDigit("3") }
                gridBtn("+", type: .operatorType, isActive: pendingOperation == .add && isEnteringNewNumber, height: calcHeight) { setOperation(.add) }
            }

            // Row 5
            HStack(spacing: spacing) {
                gridBtn("sinh", type: .scientific, height: calcHeight) { applyScientific { sinh($0) } }
                gridBtn("cosh", type: .scientific, height: calcHeight) { applyScientific { cosh($0) } }
                gridBtn("tanh", type: .scientific, height: calcHeight) { applyScientific { tanh($0) } }
                gridBtn("π", type: .scientific, height: calcHeight) { inputConstant(Double.pi) }
                gridBtn("Rand", type: .scientific, height: calcHeight) { inputConstant(Double.random(in: 0...1)) }

                gridBtn("0", type: .number, isWide: true, height: calcHeight) { inputDigit("0") }
                gridBtn(".", type: .number, height: calcHeight) { inputDecimal() }
                gridBtn("=", type: .operatorType, height: calcHeight) { evaluate() }
            }
        }
    }

    // MARK: - Standard iPhone Keypad
    @ViewBuilder
    private func iPhoneKeypadView(geometry: GeometryProxy) -> some View {
        let spacing: CGFloat = 12
        let btnHeight: CGFloat = 76

        VStack(spacing: spacing) {
            HStack(spacing: spacing) {
                gridBtn(showClear ? "C" : "AC", type: .function, height: btnHeight) { clear() }
                gridBtn("⁺/₋", type: .function, height: btnHeight) { toggleSign() }
                gridBtn("%", type: .function, height: btnHeight) { percentage() }
                gridBtn("÷", type: .operatorType, isActive: pendingOperation == .divide && isEnteringNewNumber, height: btnHeight) { setOperation(.divide) }
            }

            HStack(spacing: spacing) {
                gridBtn("7", type: .number, height: btnHeight) { inputDigit("7") }
                gridBtn("8", type: .number, height: btnHeight) { inputDigit("8") }
                gridBtn("9", type: .number, height: btnHeight) { inputDigit("9") }
                gridBtn("×", type: .operatorType, isActive: pendingOperation == .multiply && isEnteringNewNumber, height: btnHeight) { setOperation(.multiply) }
            }

            HStack(spacing: spacing) {
                gridBtn("4", type: .number, height: btnHeight) { inputDigit("4") }
                gridBtn("5", type: .number, height: btnHeight) { inputDigit("5") }
                gridBtn("6", type: .number, height: btnHeight) { inputDigit("6") }
                gridBtn("−", type: .operatorType, isActive: pendingOperation == .subtract && isEnteringNewNumber, height: btnHeight) { setOperation(.subtract) }
            }

            HStack(spacing: spacing) {
                gridBtn("1", type: .number, height: btnHeight) { inputDigit("1") }
                gridBtn("2", type: .number, height: btnHeight) { inputDigit("2") }
                gridBtn("3", type: .number, height: btnHeight) { inputDigit("3") }
                gridBtn("+", type: .operatorType, isActive: pendingOperation == .add && isEnteringNewNumber, height: btnHeight) { setOperation(.add) }
            }

            HStack(spacing: spacing) {
                gridBtn("0", type: .number, isWide: true, height: btnHeight) { inputDigit("0") }
                gridBtn(".", type: .number, height: btnHeight) { inputDecimal() }
                gridBtn("=", type: .operatorType, height: btnHeight) { evaluate() }
            }
        }
    }

    // MARK: - Custom Button Component
    private func gridBtn(
        _ text: String,
        type: ButtonType,
        isWide: Bool = false,
        isActive: Bool = false,
        height: CGFloat = 76,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: {
            triggerHaptic()
            action()
        }) {
            ZStack(alignment: isWide ? .leading : .center) {
                RoundedRectangle(cornerRadius: isPad ? 22 : 40)
                    .fill(buttonBg(type: type, isActive: isActive))

                Text(text)
                    .font(.system(size: buttonFontSize(text: text, type: type), weight: .medium))
                    .foregroundColor(buttonFg(type: type, isActive: isActive))
                    .padding(.leading, isWide ? (isPad ? 36 : 30) : 0)
            }
        }
        .frame(height: height)
        .frame(maxWidth: isWide ? .infinity : .infinity)
    }

    private func buttonFontSize(text: String, type: ButtonType) -> CGFloat {
        if isPad {
            if text.count > 3 { return 16 }
            if text.count > 2 { return 18 }
            return 22
        } else {
            return type == .function ? 28 : 34
        }
    }

    private func buttonBg(type: ButtonType, isActive: Bool) -> Color {
        if isActive {
            return Color.white
        }
        switch type {
        case .function:
            return Color(red: 0.65, green: 0.65, blue: 0.65)
        case .operatorType:
            return Color(red: 1.0, green: 0.62, blue: 0.04)
        case .number:
            return Color(red: 0.2, green: 0.2, blue: 0.2)
        case .scientific:
            return Color(red: 0.15, green: 0.15, blue: 0.15)
        case .memory:
            return Color(red: 0.25, green: 0.25, blue: 0.25)
        }
    }

    private func buttonFg(type: ButtonType, isActive: Bool) -> Color {
        if isActive {
            return Color(red: 1.0, green: 0.62, blue: 0.04)
        }
        switch type {
        case .function:
            return Color.black
        case .operatorType, .number, .scientific, .memory:
            return Color.white
        }
    }

    private func triggerHaptic() {
        let generator = UIImpactFeedbackGenerator(style: .light)
        generator.impactOccurred()
    }

    private func fontSize(for text: String, isPad: Bool) -> CGFloat {
        let scale: CGFloat = isPad ? 1.4 : 1.0
        if text.count <= 6 { return 76 * scale }
        if text.count == 7 { return 64 * scale }
        if text.count == 8 { return 54 * scale }
        return 44 * scale
    }

    private func toRad(_ deg: Double) -> Double {
        isRadMode ? deg : deg * .pi / 180.0
    }

    // MARK: - Calculator Engine Operations
    private func inputDigit(_ digit: String) {
        if isError {
            displayValue = digit
            isEnteringNewNumber = false
            showClear = true
            isError = false
            return
        }

        let current = isEnteringNewNumber ? "" : displayValue.replacingOccurrences(of: ",", with: "")
        if current.replacingOccurrences(of: ".", with: "").replacingOccurrences(of: "-", with: "").count >= 12 {
            return
        }

        let newDisplay = (current == "0") ? digit : current + digit
        displayValue = formatNumber(newDisplay)
        isEnteringNewNumber = false
        showClear = true
    }

    private func inputDecimal() {
        if isError {
            displayValue = "0."
            isEnteringNewNumber = false
            showClear = true
            isError = false
            return
        }
        let raw = isEnteringNewNumber ? "0" : displayValue.replacingOccurrences(of: ",", with: "")
        if !raw.contains(".") {
            displayValue = formatNumber(raw + ".")
            isEnteringNewNumber = false
            showClear = true
        }
    }

    private func inputConstant(_ val: Double) {
        displayValue = formatNumber(val)
        isEnteringNewNumber = false
        showClear = true
    }

    private func applyScientific(_ fn: (Double) -> Double) {
        if isError { return }
        let currentVal = Double(displayValue.replacingOccurrences(of: ",", with: "")) ?? 0.0
        let res = fn(currentVal)
        if res.isNaN || res.isInfinite {
            displayValue = "Error"
            isError = true
        } else {
            displayValue = formatNumber(res)
            isEnteringNewNumber = true
        }
    }

    private func setOperation(_ op: Operation) {
        if isError { return }
        let currentVal = Double(displayValue.replacingOccurrences(of: ",", with: "")) ?? 0.0

        if let accum = accumulator, let pending = pendingOperation, !isEnteringNewNumber {
            if let res = calculate(accum, currentVal, op: pending) {
                let opSymbol = opSymbolText(pending)
                let item = CalculationHistoryItem(expression: "\(formatNumber(accum)) \(opSymbol) \(formatNumber(currentVal))", result: formatNumber(res))
                history.append(item)

                displayValue = formatNumber(res)
                expressionText = "\(formatNumber(res)) \(opSymbolText(op))"
                accumulator = res
                pendingOperation = op
                isEnteringNewNumber = true
            } else {
                displayValue = "Error"
                isError = true
            }
        } else {
            accumulator = currentVal
            pendingOperation = op
            expressionText = "\(formatNumber(currentVal)) \(opSymbolText(op))"
            isEnteringNewNumber = true
        }
    }

    private func evaluate() {
        if isError { return }
        let currentVal = Double(displayValue.replacingOccurrences(of: ",", with: "")) ?? 0.0

        if let op = pendingOperation, let accum = accumulator {
            if let res = calculate(accum, currentVal, op: op) {
                let opSymbol = opSymbolText(op)
                let item = CalculationHistoryItem(expression: "\(formatNumber(accum)) \(opSymbol) \(formatNumber(currentVal))", result: formatNumber(res))
                history.append(item)

                displayValue = formatNumber(res)
                expressionText = "\(formatNumber(accum)) \(opSymbol) \(formatNumber(currentVal)) ="
                accumulator = nil
                pendingOperation = nil
                isEnteringNewNumber = true
                lastOperation = op
                lastOperand = currentVal
            } else {
                displayValue = "Error"
                isError = true
            }
        } else if let lastOp = lastOperation, let lastOpnd = lastOperand {
            if let res = calculate(currentVal, lastOpnd, op: lastOp) {
                let opSymbol = opSymbolText(lastOp)
                let item = CalculationHistoryItem(expression: "\(formatNumber(currentVal)) \(opSymbol) \(formatNumber(lastOpnd))", result: formatNumber(res))
                history.append(item)

                displayValue = formatNumber(res)
                expressionText = "\(formatNumber(currentVal)) \(opSymbol) \(formatNumber(lastOpnd)) ="
                isEnteringNewNumber = true
            } else {
                displayValue = "Error"
                isError = true
            }
        }
    }

    private func opSymbolText(_ op: Operation) -> String {
        switch op {
        case .add: return "+"
        case .subtract: return "−"
        case .multiply: return "×"
        case .divide: return "÷"
        case .power: return "^"
        }
    }

    private func clear() {
        if showClear && !isError {
            displayValue = "0"
            isEnteringNewNumber = true
            showClear = false
        } else {
            displayValue = "0"
            expressionText = ""
            accumulator = nil
            pendingOperation = nil
            isEnteringNewNumber = true
            showClear = false
            lastOperation = nil
            lastOperand = nil
            isError = false
        }
    }

    private func toggleSign() {
        if isError || displayValue == "0" { return }
        if let val = Double(displayValue.replacingOccurrences(of: ",", with: "")) {
            displayValue = formatNumber(-val)
        }
    }

    private func percentage() {
        if isError { return }
        let currentVal = Double(displayValue.replacingOccurrences(of: ",", with: "")) ?? 0.0
        let res: Double
        if let accum = accumulator, pendingOperation != nil {
            res = accum * (currentVal / 100.0)
        } else {
            res = currentVal / 100.0
        }
        displayValue = formatNumber(res)
    }

    private func backspace() {
        if isError || isEnteringNewNumber { return }
        let raw = displayValue.replacingOccurrences(of: ",", with: "")
        if raw.count <= 1 || (raw.count == 2 && raw.hasPrefix("-")) {
            displayValue = "0"
            isEnteringNewNumber = true
            showClear = false
        } else {
            let trimmed = String(raw.dropLast())
            displayValue = formatNumber(trimmed)
        }
    }

    private func calculate(_ op1: Double, _ op2: Double, op: Operation) -> Double? {
        switch op {
        case .add: return op1 + op2
        case .subtract: return op1 - op2
        case .multiply: return op1 * op2
        case .divide: return op2 == 0 ? nil : op1 / op2
        case .power: return pow(op1, op2)
        }
    }

    private func formatNumber(_ num: Double) -> String {
        return formatter.string(from: NSNumber(value: num)) ?? "\(num)"
    }

    private func formatNumber(_ str: String) -> String {
        if str == "Error" || str.isEmpty { return str }
        let hasDot = str.hasSuffix(".")
        let parts = str.components(separatedBy: ".")
        let intPart = parts[0].replacingOccurrences(of: ",", with: "")
        let decPart = parts.count > 1 ? parts[1] : nil

        let formattedInt: String
        if let val = Double(intPart) {
            formattedInt = formatter.string(from: NSNumber(value: val)) ?? intPart
        } else {
            formattedInt = intPart
        }

        if hasDot { return formattedInt + "." }
        if let dec = decPart { return formattedInt + "." + dec }
        return formattedInt
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        Group {
            ContentView()
                .previewDevice(PreviewDevice(rawValue: "iPhone 15 Pro"))
                .previewDisplayName("iPhone 15 Pro")

            ContentView()
                .previewDevice(PreviewDevice(rawValue: "iPad Pro (12.9-inch)"))
                .previewDisplayName("iPad Pro 12.9\"")
        }
    }
}
