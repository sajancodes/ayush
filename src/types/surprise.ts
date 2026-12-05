export type SkyMood = 'pastel' | 'twilight' | 'celebration';

export interface MemoryPhoto {
  id: number;
  src: string;
  caption: string;
  subCaption: string;
  tilt: number;
}

export interface BurstEvent {
  id: number;
  x: number;
  y: number;
  count?: number;
  palette?: string[];
}

export interface SurpriseConfig {
  recipientName: string;
  passcode: string;
  passcodeHint: string;
  balloonWords: [string, string, string, string];
  bouquetNotes: string[];
  letterParagraphs: string[];
  senderSignoff: string;
  photos: MemoryPhoto[];
}

export const MEMORY_PHOTOS: MemoryPhoto[] = [
  {
    id: 1,
    src: '/assets/941091221_1621244195965960_7835164310816262404_n.jpg',
    caption: 'Your laugh is my favorite sound',
    subCaption: 'Misty hills & endless smiles',
    tilt: -3.2,
  },
  {
    id: 2,
    src: '/assets/943520428_1485459523613263_1341752808128086182_n.jpg',
    caption: 'Every moment feels like magic',
    subCaption: 'Flowers for my favorite heart',
    tilt: 2.6,
  },
  {
    id: 3,
    src: '/assets/941590332_1146953701589678_2137275029749674418_n.jpg',
    caption: 'Twin hearts in blush pink',
    subCaption: 'My favorite smile in the world',
    tilt: -2.1,
  },
  {
    id: 4,
    src: '/assets/940858461_3717124195104186_7648464875192553371_n.jpg',
    caption: 'Home is wherever you are',
    subCaption: 'Always held close',
    tilt: 3.4,
  },
  {
    id: 5,
    src: '/assets/941203344_1831823278048793_1660119827382357989_n.jpg',
    caption: 'Quiet moments, endless peace',
    subCaption: 'Right beside each other',
    tilt: -2.5,
  },
  {
    id: 6,
    src: '/assets/943652836_3815129331973781_7646559828893801521_n.jpg',
    caption: 'Walking through life side by side',
    subCaption: 'Hand in hand under clear skies',
    tilt: 2.0,
  },
  {
    id: 7,
    src: '/assets/943887639_1165733079184190_615176057746732356_n.jpg',
    caption: 'My favorite place to rest',
    subCaption: 'Warmth in every glance',
    tilt: -3.1,
  },
  {
    id: 8,
    src: '/assets/944583809_1583155696913001_3407715212783349833_n.jpg',
    caption: 'You fill every day with joy',
    subCaption: 'Little hearts everywhere',
    tilt: 2.3,
  },
  {
    id: 9,
    src: '/assets/942676514_1698974405284255_3350227148580440329_n.jpg',
    caption: 'So lucky to call you mine',
    subCaption: 'Today and every tomorrow',
    tilt: -1.8,
  },
  {
    id: 10,
    src: '/assets/943520428_1031485625956555_7782666775010882310_n.jpg',
    caption: 'Above the clouds with you',
    subCaption: 'Right where I belong',
    tilt: 2.8,
  },
];

export const DEFAULT_CONFIG: SurpriseConfig = {
  recipientName: 'Geeta',
  passcode: '1206',
  passcodeHint: 'Our special four-digit anniversary date',
  balloonWords: ['Forever', 'starts', 'with', 'you'],
  bouquetNotes: [
    'Every year with you is my favorite',
    'Still falling for you every day',
    'My heart, my home, my always',
    'Forever feels too short with you',
    'Cheers to us & every tomorrow',
    'So lucky to love you, Geeta',
  ],
  letterParagraphs: [
    'Happy Anniversary, Nani — to the one who has turned every ordinary day of my life into my favorite story.',
    'Looking back at every laugh we have shared, every quiet evening together, and every place we have stood side by side, my heart only grows fuller knowing I get to love you.',
    'Thank you for your tenderness, your patience, and the effortless way you make the world feel softer and brighter just by holding my hand.',
    'Here is to every memory behind us and every beautiful chapter still waiting ahead. I choose you today, tomorrow, and for all of our years to come.',
  ],
  senderSignoff: 'Forever & always yours,\nAayush',
  photos: MEMORY_PHOTOS,
};
