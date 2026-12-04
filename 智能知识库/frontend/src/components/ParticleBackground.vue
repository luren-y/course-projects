<template>
  <canvas ref="canvasRef" class="particle-canvas"></canvas>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'

const canvasRef = ref(null)
let animationId = null

onMounted(() => {
  const canvas = canvasRef.value
  if (!canvas) return

  const ctx = canvas.getContext('2d')
  let particles = []
  let orbs = []
  let shootingStars = []
  let mouseX = -1000, mouseY = -1000
  let time = 0

  const resize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }
  resize()
  window.addEventListener('resize', resize)

  // 鼠标跟踪
  window.addEventListener('mousemove', (e) => {
    mouseX = e.clientX
    mouseY = e.clientY
  })

  // ===== 粒子类 =====
  class Particle {
    constructor() {
      this.reset(true)
    }
    reset(init = false) {
      this.x = Math.random() * canvas.width
      this.y = Math.random() * canvas.height
      this.size = Math.random() * 3 + 0.5
      this.speedX = (Math.random() - 0.5) * 0.8
      this.speedY = (Math.random() - 0.5) * 0.8
      this.opacity = Math.random() * 0.6 + 0.1
      // 颜色：蓝-紫渐变
      this.hue = 210 + Math.random() * 60 // 210-270 (蓝到紫)
      this.lightness = 50 + Math.random() * 30
      this.pulse = Math.random() * Math.PI * 2
      this.pulseSpeed = 0.01 + Math.random() * 0.02
      this.shape = Math.random() > 0.7 ? 'star' : 'circle' // 部分粒子为星形
    }
    update() {
      this.x += this.speedX
      this.y += this.speedY
      this.pulse += this.pulseSpeed
      this.opacity = (Math.sin(this.pulse) * 0.3 + 0.5) * 0.6 + 0.1

      // 边界回弹
      if (this.x < 0 || this.x > canvas.width) this.speedX *= -1
      if (this.y < 0 || this.y > canvas.height) this.speedY *= -1

      // 鼠标吸引力
      const dx = mouseX - this.x
      const dy = mouseY - this.y
      const dist = Math.sqrt(dx * dx + dy * dy)
      if (dist < 200) {
        const force = (200 - dist) / 200 * 0.02
        this.speedX += dx * force * 0.01
        this.speedY += dy * force * 0.01
        // 限制最大速度
        const maxSpeed = 2
        const spd = Math.sqrt(this.speedX ** 2 + this.speedY ** 2)
        if (spd > maxSpeed) {
          this.speedX = (this.speedX / spd) * maxSpeed
          this.speedY = (this.speedY / spd) * maxSpeed
        }
      }
    }
    draw() {
      const color = `hsla(${this.hue}, 80%, ${this.lightness}%, ${this.opacity})`
      ctx.beginPath()
      if (this.shape === 'star') {
        // 四角星
        const s = this.size * 2
        const spikes = 4
        for (let i = 0; i < spikes * 2; i++) {
          const r = i % 2 === 0 ? s : s * 0.4
          const angle = (i * Math.PI) / spikes - Math.PI / 2
          const x = this.x + Math.cos(angle) * r
          const y = this.y + Math.sin(angle) * r
          if (i === 0) ctx.moveTo(x, y)
          else ctx.lineTo(x, y)
        }
        ctx.closePath()
        ctx.fillStyle = color
        ctx.fill()
      } else {
        ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2)
        ctx.fillStyle = color
        ctx.fill()
      }
    }
  }

  // ===== 浮动光球类 =====
  class Orb {
    constructor() {
      this.reset()
    }
    reset() {
      this.x = Math.random() * canvas.width
      this.y = Math.random() * canvas.height
      this.radius = 40 + Math.random() * 80
      this.opacity = 0.02 + Math.random() * 0.04
      this.hue = 210 + Math.random() * 60
      this.angle = Math.random() * Math.PI * 2
      this.speed = 0.1 + Math.random() * 0.2
      this.radiusX = this.radius * (0.5 + Math.random() * 0.5)
      this.radiusY = this.radius * (0.3 + Math.random() * 0.4)
    }
    update() {
      this.angle += this.speed * 0.005
      this.x += Math.sin(this.angle) * 0.3
      this.y += Math.cos(this.angle * 0.7) * 0.2
      // 边界循环
      if (this.x < -this.radius) this.x = canvas.width + this.radius
      if (this.x > canvas.width + this.radius) this.x = -this.radius
      if (this.y < -this.radius) this.y = canvas.height + this.radius
      if (this.y > canvas.height + this.radius) this.y = -this.radius
    }
    draw() {
      const gradient = ctx.createRadialGradient(this.x, this.y, 0, this.x, this.y, this.radius)
      gradient.addColorStop(0, `hsla(${this.hue}, 80%, 60%, ${this.opacity * 2})`)
      gradient.addColorStop(0.5, `hsla(${this.hue}, 60%, 40%, ${this.opacity})`)
      gradient.addColorStop(1, `hsla(${this.hue}, 40%, 20%, 0)`)
      ctx.beginPath()
      ctx.arc(this.x, this.y, this.radius, 0, Math.PI * 2)
      ctx.fillStyle = gradient
      ctx.fill()
    }
  }

  // ===== 流星类 =====
  class ShootingStar {
    constructor() {
      this.reset()
    }
    reset() {
      this.x = Math.random() * canvas.width * 1.5 - canvas.width * 0.25
      this.y = -20
      this.length = 60 + Math.random() * 100
      this.speed = 6 + Math.random() * 8
      this.angle = Math.PI / 4 + Math.random() * Math.PI / 6
      this.opacity = 0.5 + Math.random() * 0.5
      this.life = 0
      this.maxLife = 60 + Math.random() * 40
      this.active = false
      // 随机延迟出现
      this.delay = Math.random() * 8000
      this.born = Date.now()
    }
    update() {
      if (!this.active) {
        if (Date.now() - this.born > this.delay) {
          this.active = true
          this.life = 0
        }
        return
      }
      this.life++
      this.x += Math.cos(this.angle) * this.speed
      this.y += Math.sin(this.angle) * this.speed
      this.opacity *= 0.97
      if (this.life > this.maxLife || this.opacity < 0.01) {
        this.reset()
        this.born = Date.now()
      }
    }
    draw() {
      if (!this.active) return
      const endX = this.x - Math.cos(this.angle) * this.length
      const endY = this.y - Math.sin(this.angle) * this.length
      const gradient = ctx.createLinearGradient(this.x, this.y, endX, endY)
      gradient.addColorStop(0, `rgba(255, 255, 255, ${this.opacity})`)
      gradient.addColorStop(0.3, `rgba(180, 200, 255, ${this.opacity * 0.5})`)
      gradient.addColorStop(1, 'rgba(180, 200, 255, 0)')
      ctx.beginPath()
      ctx.moveTo(this.x, this.y)
      ctx.lineTo(endX, endY)
      ctx.strokeStyle = gradient
      ctx.lineWidth = 2
      ctx.stroke()
    }
  }

  // 初始化
  const particleCount = Math.min(150, Math.floor(canvas.width * canvas.height / 8000))
  for (let i = 0; i < particleCount; i++) {
    particles.push(new Particle())
  }
  // 光球
  const orbCount = Math.min(6, Math.floor(canvas.width / 400))
  for (let i = 0; i < orbCount; i++) {
    orbs.push(new Orb())
  }
  // 流星
  const starCount = 3
  for (let i = 0; i < starCount; i++) {
    shootingStars.push(new ShootingStar())
  }

  // 粒子连线
  const drawLines = () => {
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const dist = Math.sqrt(dx * dx + dy * dy)
        const maxDist = 120

        if (dist < maxDist) {
          const opacity = (1 - dist / maxDist) * 0.3
          const hue = (particles[i].hue + particles[j].hue) / 2
          ctx.beginPath()
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.strokeStyle = `hsla(${hue}, 70%, 60%, ${opacity})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }
  }

  // 鼠标连线
  const drawMouseConnection = () => {
    for (const p of particles) {
      const dx = p.x - mouseX
      const dy = p.y - mouseY
      const dist = Math.sqrt(dx * dx + dy * dy)
      if (dist < 200) {
        const opacity = (1 - dist / 200) * 0.6
        ctx.beginPath()
        ctx.moveTo(p.x, p.y)
        ctx.lineTo(mouseX, mouseY)
        ctx.strokeStyle = `hsla(${p.hue}, 80%, 70%, ${opacity})`
        ctx.lineWidth = 1
        ctx.stroke()
      }
    }
  }

  // 动画循环
  const animate = () => {
    time++
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    // 动态渐变背景
    const hue1 = 220 + Math.sin(time * 0.001) * 10
    const hue2 = 260 + Math.cos(time * 0.0012) * 15
    const gradient = ctx.createLinearGradient(0, 0, canvas.width, canvas.height)
    gradient.addColorStop(0, `hsl(${hue1}, 60%, 8%)`)
    gradient.addColorStop(0.5, `hsl(${(hue1 + hue2) / 2}, 50%, 12%)`)
    gradient.addColorStop(1, `hsl(${hue2}, 55%, 6%)`)
    ctx.fillStyle = gradient
    ctx.fillRect(0, 0, canvas.width, canvas.height)

    // 绘制光球（背景层）
    for (const orb of orbs) {
      orb.update()
      orb.draw()
    }

    // 绘制粒子
    for (const p of particles) {
      p.update()
      p.draw()
    }

    // 连线
    drawLines()
    drawMouseConnection()

    // 流星
    for (const star of shootingStars) {
      star.update()
      star.draw()
    }

    animationId = requestAnimationFrame(animate)
  }

  animate()
})

onBeforeUnmount(() => {
  if (animationId) cancelAnimationFrame(animationId)
})
</script>

<style scoped>
.particle-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}
</style>
