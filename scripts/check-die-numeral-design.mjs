#!/usr/bin/env node
// Design-fit: die numerals use the bundled Manrope family with a bundled weight.
import { readFileSync } from 'node:fs';

const fail = (msg) => { console.error(`NUMERAL DESIGN FAIL: ${msg}`); process.exit(1); };

const dieFace = readFileSync(
    'app/src/main/kotlin/com/patbaumgartner/android/diceroller/ui/components/DieFace.kt', 'utf8',
);

// Check that the numeral Text uses the Manrope family
if (!/fontFamily\s*=\s*DiceRollerFontFamily/.test(dieFace)) {
    fail('DieFace numeral does not use DiceRollerFontFamily');
}

// Check that the numeral uses a bundled weight (SemiBold is the closest to Bold)
if (!/fontWeight\s*=\s*FontWeight\.SemiBold/.test(dieFace)) {
    fail('DieFace numeral does not use a bundled Manrope weight (SemiBold)');
}

// Check that all Text() calls in DieFace.kt use the proper design system
// Either fontFamily = DiceRollerFontFamily or style = MaterialTheme.typography.*
const lines = dieFace.split('\n');
let inTextCall = false;
let textStartLine = 0;

for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    if (/Text\(/.test(line)) {
        // Scan forward to find end of Text call
        let depth = 0;
        let j = i;
        let foundEnd = false;
        while (j < lines.length) {
            for (const ch of lines[j]) {
                if (ch === '(') depth++;
                else if (ch === ')') {
                    depth--;
                    if (depth === 0) {
                        foundEnd = true;
                        break;
                    }
                }
            }
            if (foundEnd) break;
            j++;
        }
        const textCall = lines.slice(i, j + 1).join('\n');
        // Check if this Text has proper styling
        const hasFontFamily = /fontFamily\s*=\s*DiceRollerFontFamily/.test(textCall);
        const hasStyle = /style\s*=\s*MaterialTheme\.typography/.test(textCall);
        if (!hasFontFamily && !hasStyle) {
            fail('Text in DieFace.kt line ' + (i + 1) + ' lacks fontFamily= or style= (must use Manrope family)');
        }
        i = j; // Skip to end of this Text call
    }
}

console.log('NUMERAL DESIGN OK');