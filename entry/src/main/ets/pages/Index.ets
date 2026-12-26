import { common } from '@kit.AbilityKit'
import { resourceManager } from '@kit.LocalizationKit'
import { fileIo } from '@kit.CoreFileKit'

interface Game {
  start(manager: resourceManager.ResourceManager, dir: string): void
  status(): number
  suspend(paused: boolean): void
  nameRequest(): string | undefined
  nameResult(value: string): void
}

@Entry
@Component
struct Index {
  @State progress: string = '正在加载游戏资源…'
  @State editing: boolean = false
  @State value: string = ''
  @State previousCrash: boolean = AppStorage.get<boolean>('recoverGame') ?? false
  @State failed: boolean = false
  @State restarting: boolean = false
  @State restartError: boolean = false
  private foreground: boolean = true
  private visibleSurface: boolean = true
  private game?: Game
  private poll: number = -1

  private begin(api: Game): void {
    const host = this.getUIContext().getHostContext()
    if (!host) {
      return
    }
    this.game = api
    api.start(host.resourceManager, host.filesDir)
    this.syncVisibility()
    clearInterval(this.poll)
    this.poll = setInterval(() => {
      const status = api.status()
      if (status === 3) {
        clearInterval(this.poll)
        this.restart()
        return
      }
      if (status < 0) {
        this.editing = false
        this.failed = true
        this.progress = status === -1 ? '未能读取资源包，请重新安装完整包。' : '游戏运行异常，可禁用所有 Mods 后重试。'
        clearInterval(this.poll)
        return
      }
      if (status === 2) {
        clearInterval(this.poll)
        const ability = host as common.UIAbilityContext
        ability.terminateSelf().catch(() => { this.progress = '游戏已退出' })
        return
      }
      if (status === 1 && this.progress.length) {
        this.progress = ''
      }
      if (!this.editing) {
        const initial = api.nameRequest()
        if (initial !== undefined) {
          this.value = initial
          this.editing = true
          setTimeout(() => this.getUIContext().getFocusController().requestFocus('name'), 80)
        }
      }
    }, 150)
  }

  private restart(): void {
    if (this.restarting) return
    const host = this.getUIContext().getHostContext() as common.UIAbilityContext
    this.restarting = true
    this.restartError = false
    this.progress = '正在重启游戏…'
    try {
      host.getApplicationContext().restartApp({
        bundleName: host.abilityInfo.bundleName,
        abilityName: host.abilityInfo.name
      })
    } catch (error) {
      console.error('Game restart failed', JSON.stringify(error))
      this.restarting = false
      this.restartError = true
      this.progress = '未能自动重启，请稍后重试或重新打开游戏。'
    }
  }

  private recover(disable: boolean): void {
    if (this.restarting) return
    if (disable) {
      const host = this.getUIContext().getHostContext() as common.UIAbilityContext
      try {
        // Consumed by the game before initializing mods. Never rewrite game saves from ArkUI.
        const flag = fileIo.openSync(host.filesDir + '/.disable-mods', fileIo.OpenMode.CREATE | fileIo.OpenMode.WRITE_ONLY)
        fileIo.closeSync(flag)
      } catch (error) {
        console.error('Could not request mod recovery', JSON.stringify(error))
        this.progress = '无法保存禁用请求，请检查存储空间后重试。'
        return
      }
    }
    if (this.previousCrash && !this.restartError) {
      AppStorage.setOrCreate('recoverGame', false)
      this.previousCrash = false
      this.progress = '正在加载游戏资源…'
      return
    }
    this.restart()
  }

  private commit(): void {
    if (this.editing) {
      this.game?.nameResult(this.value.trim())
      this.editing = false
    }
  }

  private syncVisibility(): void {
    this.game?.suspend(!this.foreground || !this.visibleSurface)
  }

  onPageShow(): void {
    this.foreground = true
    this.syncVisibility()
  }

  onPageHide(): void {
    this.foreground = false
    this.syncVisibility()
  }

  aboutToDisappear(): void {
    this.foreground = false
    this.syncVisibility()
    clearInterval(this.poll)
  }

  build() {
    Stack({alignContent: Alignment.Center}) {
      if (!this.previousCrash) {
        XComponent({ id: 'menu', type: XComponentType.SURFACE, libraryname: 'slaythespire' })
        .height('100%')
        .width('100%')
        .onVisibleAreaChange([0.0], (visible: boolean) => {
          this.visibleSurface = visible
          this.syncVisibility()
        })
        .onLoad((api?: object) => {
          if (api) {
            this.begin(api as Game)
          }
        })
      }
      if (this.previousCrash || this.failed || this.restartError || this.restarting) {
        Column({ space: 18 }) {
          Text(this.previousCrash ? '上次游戏异常退出' : this.progress)
            .fontColor('#F8D98A').fontSize(20).textAlign(TextAlign.Center)
          if (this.previousCrash) {
            Text(this.progress === '正在加载游戏资源…' ? '可先禁用所有 Mods，再进入主菜单。存档会保留。' : this.progress)
              .fontColor('#DFD4B4').fontSize(15)
          }
          if (!this.restarting) {
            Row({ space: 18 }) {
              Button(this.previousCrash ? '正常启动' : '重新启动').backgroundColor('#364D5B')
                .onClick(() => this.recover(false))
              Button('禁用所有 Mods').backgroundColor('#E3BF72').fontColor('#192735')
                .onClick(() => this.recover(true))
            }
          }
        }.width('100%').height('100%').justifyContent(FlexAlign.Center).backgroundColor('#111E27')
      } else if (this.progress.length > 0) {
        Text(this.progress).fontColor('#DFD4B4').fontSize(15).backgroundColor(Color.Black)
      }
      if (this.editing) {
        Column() {
          Row({ space: 10 }) {
            TextInput({text: this.value, placeholder: '输入你的名字'})
              .id('name').width('45%').height(44).fontColor('#1A2730').backgroundColor('#F5F6F8').placeholderColor('#52646C').maxLength(16)
              .enterKeyType(EnterKeyType.Done)
              .onChange((s: string) => { this.value = s })
              .onSubmit(() => { this.commit() })
            Button('完成').height(44).enabled(this.value.trim().length > 0).onClick(() => { this.commit() })
            Button('取消').height(44).onClick(() => { this.value = ''; this.commit() })
          }.padding(12).backgroundColor('#EA22323B').borderRadius(16)
        }.padding({top: 12}).width('100%').height('100%')
         .backgroundColor('#40000000').onClick(() => {})
      }
    }.width('100%').height('100%')
     .backgroundColor(Color.Black)
  }
}
