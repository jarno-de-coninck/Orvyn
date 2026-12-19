const themes = [
  ['Koi Pond', 'koi-ripples', '#106862', '#a3f6e5'],
  ['Orbital Dawn', 'orbital-drift', '#563772', '#dfc0ff'],
  ['Sakura Tram', 'sakura-petals', '#713953', '#ffb2cc']
]
const root = document.querySelector('#sky')
const video = root.querySelector('video')
const motion = root.querySelector('.motion')
const chooser = root.querySelector('.chooser')
const reduced = matchMedia('(prefers-reduced-motion: reduce)')
let index = 0
let playing = !reduced.matches && !navigator.connection?.saveData
let inView = true

function sync() {
  document.body.toggleAttribute("data-still", !playing || !inView)
  document.dispatchEvent(new Event("orvyn-motion"))
  if (playing && inView && !document.hidden) {
    if (!video.src) video.src = 'media/' + themes[index][1] + '.mp4'
    video.play().catch(error => {
      if (error.name !== 'AbortError') {
        playing = false
        sync()
      }
    })
  } else video.pause()
  motion.setAttribute('aria-label', playing ? 'Pause animation' : 'Play animation')
  motion.querySelector('path').setAttribute('d', playing ? 'M4 2h3v14H4zM11 2h3v14h-3z' : 'M4 2v14l11-7z')
}

function show(delta) {
  index = (index + delta + themes.length) % themes.length
  const [name, id, bg, accent] = themes[index]
  root.style.setProperty('--glow', bg)
  root.style.setProperty('--highlight', accent)
  document.querySelector('#counter').textContent = 'Theme 0' + (index + 1) + ' / 03'
  document.querySelector('#name').textContent = name
  video.setAttribute('aria-label', name + ' Home screen recording')
  video.poster = 'media/' + id + '.webp'
  video.removeAttribute('src')
  video.load()
  sync()
}
motion.hidden = chooser.hidden = false
chooser.firstElementChild.onclick = () => show(-1)
chooser.lastElementChild.onclick = () => show(1)
motion.onclick = () => { playing = !playing; sync() }
reduced.addEventListener('change', () => { playing = !reduced.matches; sync() })
document.addEventListener('visibilitychange', sync)
new IntersectionObserver(([entry]) => {
  inView = entry.isIntersecting
  sync()
}).observe(video)
let x
video.addEventListener('touchstart', event => { x = event.touches[0].clientX }, {passive: true})
video.addEventListener('touchend', event => {
  const change = event.changedTouches[0].clientX - x
  if (Math.abs(change) > 50) show(change > 0 ? -1 : 1)
}, {passive: true})
sync()
