// The BRAVIA 5 list: the TV gets it first, and it never touches what the owner uses.
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'
import { beforeAll, expect, it } from 'vitest'
import * as D from '../src/main/debloat'
import { configurePaths } from '../src/main/paths'

beforeAll(() => configurePaths(resolve('resources'), resolve('.cytv-data')))

const read = (f: string) => D.parseList(readFileSync(resolve(f), 'utf8'))
const list = read('resources/lists/sony-bravia-5/debloat.txt')
const off = list.entries.filter((e) => e.suggested).map((e) => e.pkg)

it('is the first match for a BRAVIA 5', () => {
  const probe = { model: 'BRAVIA 4K AE2', device: 'BRAVIA_AE2', product: 'BRAVIA_AE2_PA', manufacturer: 'Sony', host: '192.0.2.1' }
  expect(D.lists(probe as never).filter((l) => l.id !== 'custom')[0].id).toBe('sony-bravia-5')
})

it('keeps the mic button, USB and DLNA, gestures, preloaded apps, and what the TV needs', () => {
  for (const p of ['com.google.android.katniss', 'com.sony.dtv.smartmediaapp', 'com.sony.huey.dlna.module', 'com.sonyericsson.dlna', 'com.sony.dtv.gestureapp',
    'com.google.android.youtube.tvmusic', 'com.crunchyroll.crunchyroid', 'com.sonypicturescore', 'com.google.android.play.games', 'com.google.android.videos',
    'com.sony.dtv.airplayapp', 'com.sony.dtv.sensingfusionservice', 'com.google.android.tungsten.setupwraith']) expect(off).not.toContain(p)
})

it('leaves HDMI, Bluetooth and sound alone, for a console with Bluetooth headphones', () => {
  expect(off.filter((p) => /hdmi|cec|bluetooth|tvinput|audio|sound|tvapi|sonysystemservice/i.test(p))).toEqual([])
  expect(off.filter(D.isCore)).toEqual([])
})
