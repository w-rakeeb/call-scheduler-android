package com.wrakeeb.callscheduler;

enum Palette {
    // Keep the original preference key for people who already chose Apricot.
    DAYBREAK("Apricot","Peach and graphite",
        new Colors(0xFAF4ED,0xFFFDFA,0xF3E7D9,0xE5D3BF,0x30231B,0x6C5849,0x99431A,0xFFFFFF,0xF8E0CB,0x99431A),
        new Colors(0x11121B,0x1D1F2C,0x292B3B,0x393D50,0xFCF6F0,0xBDBECC,0xFFBC88,0x381F11,0x352B2B,0xFFBC88)),
    MINT("Mint","Jade and carbon",
        new Colors(0xF1F5F3,0xFFFFFF,0xE4EBE8,0xD6E0DB,0x10231D,0x4C6059,0x006748,0xFFFFFF,0xD2F5E3,0x00734C),
        new Colors(0x0E1213,0x191F20,0x252E2E,0x323D3B,0xF4F8F6,0xADBDB8,0x83F2BE,0x09281F,0x18382E,0x83F2BE)),
    RED("Red","Scarlet and charcoal",
        new Colors(0xFBF3F3,0xFFFFFF,0xF3E4E4,0xE9CDCD,0x24141A,0x69535B,0xAE2337,0xFFFFFF,0xFBE2E4,0xAA2233),
        new Colors(0x150F12,0x251C20,0x34262B,0x48373B,0xFFF4F5,0xCCB9BC,0xFF8188,0x390810,0x402428,0xFF8188)),
    GRAY("Gray","Silver and graphite",
        new Colors(0xEEF0F3,0xFFFFFF,0xE2E5EC,0xCFD4DC,0x1C232C,0x515C69,0x414B5B,0xFFFFFF,0xDEE4EB,0x445064),
        new Colors(0x15171B,0x202329,0x2C3037,0x41464E,0xF1F3F6,0xBAC2CD,0xCED8E7,0x1B2129,0x2D333B,0xCED8E7)),
    GLACIER("Glacier", "Ice blue and graphite",
        new Colors(0xf2f5fa,0xffffff,0xe6edf7,0xd4dce8,0x142039,0x505e72,0x335a96,0xffffff,0xe1edff,0x305991),
        new Colors(0x101216,0x1a1e25,0x242a34,0x383f4c,0xf3f4f6,0xb8bfcb,0xb0c8f7,0x121b2b,0x23324a,0xb0c8f7)),
    INSTRUMENT_SERIF("Instrument Serif", "Ivory and ink · display serif",
            R.font.instrument_serif, null, 0xF2F1EC, 0x181916, true,
            new Colors(0xF2F1EC, 0xFAF9F5, 0xE8E6DE, 0xD9D6CD, 0x181916,
                    0x54554D, 0x42473D, 0xFFFFFF, 0xE4E5DA, 0x686C60),
            new Colors(0x181916, 0x22231E, 0x30312B, 0x3E4036, 0xF2F1EC,
                    0xC1C0B4, 0xDDD9C7, 0x24241C, 0x39382F, 0xD2C9AB)),
    GENERAL_SANS("General Sans", "Warm stone · grotesk",
            0, "GeneralSans-Variable.ttf", 0xD9D2C8, 0x171612, false,
            new Colors(0xD9D2C8, 0xE9E4DA, 0xD0C7BB, 0xBDB4A6, 0x1C1916,
                    0x4B423A, 0x4F4035, 0xFFFFFF, 0xCDC0B0, 0x6C5645),
            new Colors(0x24211D, 0x2D2924, 0x39322B, 0x4B4137, 0xF3EEE6,
                    0xCEC0B0, 0xD9C1A9, 0x2D2218, 0x48392D, 0xCEAF92)),
    GEIST("Geist", "Carbon and paper · interface sans",
            R.font.geist, null, 0x1F1F1F, 0xFFFFFF, false,
            new Colors(0xF2F2F2, 0xFCFCFC, 0xE6E6E6, 0xD8D8D8, 0x1F1F1F,
                    0x505050, 0x292929, 0xFFFFFF, 0xE0E0E0, 0x595959),
            new Colors(0x1F1F1F, 0x272727, 0x323232, 0x404040, 0xF7F7F7,
                    0xC0C0C0, 0xEBEBEB, 0x1B1B1B, 0x393939, 0xD2D2D2)),
    SATOSHI("Satoshi", "Ultramarine · geometric sans",
            0, "Satoshi-Variable.ttf", 0x3B4FD2, 0xFFFFFF, false,
            new Colors(0xEBEDFA, 0xF7F8FF, 0xE0E4F7, 0xCCD2EF, 0x1C2246,
                    0x48537A, 0x3B4FD2, 0xFFFFFF, 0xDFE4FE, 0x3B4FD2),
            new Colors(0x141834, 0x20264A, 0x2B335F, 0x394477, 0xF1F3FF,
                    0xBBC4EF, 0xAEBBFF, 0x141D58, 0x313E77, 0xA7B3FF)),
    CAL_SANS("Cal Sans", "Coral and warm ink · display sans",
            R.font.cal_sans, null, 0xE2664C, 0x260F0A, true,
            new Colors(0xF8E7DE, 0xFFF3ED, 0xF0D9CD, 0xE3C8BB, 0x311E19,
                    0x67483E, 0x9A3829, 0xFFFFFF, 0xF5D7CA, 0xA44B37),
            new Colors(0x2B1B19, 0x382320, 0x48302A, 0x5B3C34, 0xFFF0E9,
                    0xDEC0B4, 0xFFA38C, 0x37140D, 0x56342B, 0xFFA38C)),
    INTER("Inter", "Sage and white · interface sans",
            R.font.inter, null, 0x6F8A6B, 0x111A11, false,
            new Colors(0xE7EDE4, 0xF4F7F1, 0xDCE5D8, 0xCAD6C7, 0x1C291B,
                    0x455843, 0x3C5B38, 0xFFFFFF, 0xD8E5D4, 0x516E4C),
            new Colors(0x1B241A, 0x252F24, 0x303D2E, 0x415041, 0xEFF4EC,
                    0xBCCCB9, 0xB3CFAE, 0x1C2B1B, 0x374936, 0xAAC7A5)),
    EVERGREEN("Evergreen", "Muted green and sage",
            new Colors(0xF0F5F3,0xFCFFFE,0xE4EEEA,0xCADBD5,0x172A25,0x4B645C,0x29695C,0xFFFFFF,0xDAEEE8,0x25665A),
            new Colors(0x101816,0x192420,0x23322E,0x344943,0xECF5F0,0xABBFBA,0x93D2BF,0x102D26,0x233F38,0x8DD0BC)),
    GRAPHITE("Graphite", "Warm charcoal and stone",
            new Colors(0xF3F1F0, 0xFFFFFF, 0xE8E4E1, 0xDED8D5, 0x222021,
                    0x605957, 0x5A463F, 0xFFFFFF, 0xEFE6E1, 0x866D63),
            new Colors(0x0A0A0A, 0x19191A, 0x2A2A2A, 0x363636, 0xF3F1EF,
                    0xB4AEAB, 0xD6C4B9, 0x241E1B, 0x322B27, 0xC5AEA1)),
    ROSE("Rose", "Dusty rose and plum",
            new Colors(0xF7F3F5, 0xFFFCFE, 0xF1E8ED, 0xE5DAE0, 0x272027,
                    0x6D5964, 0x75455C, 0xFFFFFF, 0xF1DEE8, 0x95637B),
            new Colors(0x1D1C1D, 0x252226, 0x332C31, 0x483D44, 0xF6F2F5,
                    0xC4B4BD, 0xDFC0CF, 0x2C1F27, 0x3E2D36, 0xC493A9)),
    SLATE("Slate", "Blue-gray and gold",
            new Colors(0xF3F5F8, 0xFCFDFE, 0xE8EDF5, 0xD7E0EB, 0x202739,
                    0x506177, 0x775200, 0xFFFFFF, 0xF5E9CD, 0x927127),
            new Colors(0x18181A, 0x242631, 0x2D2C33, 0x3B4054, 0xE9EEF3,
                    0xADBCCD, 0xE7BE60, 0x302305, 0x3F3524, 0xD2AF5B));

    final String label, description;
    final Colors light, dark;
    final int font, sampleBackground, sampleInk;
    final String fontAsset;
    final boolean displayOnly;

    Palette(String label, String description, Colors light, Colors dark) {
        this(label,description,0,null,0,0,false,light,dark);
    }

    Palette(String label, String description, int font, String fontAsset,
            int sampleBackground, int sampleInk, boolean displayOnly, Colors light, Colors dark) {
        this.label=label;
        this.description=description;
        this.font=font;
        this.fontAsset=fontAsset;
        this.sampleBackground=sampleBackground | 0xff000000;
        this.sampleInk=sampleInk | 0xff000000;
        this.displayOnly=displayOnly;
        this.light=light;
        this.dark=dark;
    }

    boolean hasSpecimen() { return font!=0 || fontAsset!=null; }

    static Palette fromPreference(String name) {
        for (Palette palette : values()) {
            if (palette.name().equals(name)) return palette;
        }
        return DAYBREAK;
    }

    static final class Colors {
        final int background, surface, raised, border, ink, muted, accent, onAccent, wash, focus;

        Colors(int background, int surface, int raised, int border, int ink,
               int muted, int accent, int onAccent, int wash, int focus) {
            this.background=opaque(background);
            this.surface=opaque(surface);
            this.raised=opaque(raised);
            this.border=opaque(border);
            this.ink=opaque(ink);
            this.muted=opaque(muted);
            this.accent=opaque(accent);
            this.onAccent=opaque(onAccent);
            this.wash=opaque(wash);
            this.focus=opaque(focus);
        }

        private static int opaque(int rgb) { return rgb | 0xff000000; }
    }
}
