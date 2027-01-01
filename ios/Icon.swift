import AppKit
let xml = try XMLDocument(contentsOf: URL(fileURLWithPath: CommandLine.arguments[1]), options: [])
let paths = try xml.nodes(forXPath: "//path") as! [XMLElement]
for pixels in [120,180] {
    let bitmap = NSBitmapImageRep(bitmapDataPlanes: nil, pixelsWide: pixels, pixelsHigh: pixels, bitsPerSample: 8, samplesPerPixel: 4, hasAlpha: true, isPlanar: false, colorSpaceName: .deviceRGB, bytesPerRow: 0, bitsPerPixel: 0)!
    NSGraphicsContext.current = NSGraphicsContext(bitmapImageRep: bitmap)
    let context = NSGraphicsContext.current!.cgContext
    context.setFillColor(NSColor(srgbRed: 0.09, green: 0.08, blue: 0.14, alpha: 1).cgColor)
    context.fill(CGRect(x: 0, y: 0, width: pixels, height: pixels))
    context.translateBy(x: 0, y: CGFloat(pixels))
    context.scaleBy(x: CGFloat(pixels)/512, y: -CGFloat(pixels)/512)
    for element in paths {
        let data = element.attributes!.first(where: { $0.localName == "pathData" })!.stringValue!
        let path = NSBezierPath()
        path.windingRule = .evenOdd
        var tokens = data.split(separator: " ").makeIterator()
        while let op = tokens.next() {
            if op == "Z" { path.close(); continue }
            let p = NSPoint(x: Double(tokens.next()!)!, y: Double(tokens.next()!)!)
            if op == "M" { path.move(to: p) } else { path.line(to: p) }
        }
        NSColor(srgbRed: 238/255, green: 91/255, blue: 75/255, alpha: 1).setFill()
        path.fill()
    }
    NSGraphicsContext.current = nil
    try bitmap.representation(using: .png, properties: [:])!.write(to: URL(fileURLWithPath: "Icon60@\(pixels/60)x.png"))
}
