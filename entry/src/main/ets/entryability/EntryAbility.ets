import { UIAbility, AbilityConstant, Want } from '@kit.AbilityKit'
import { window } from '@kit.ArkUI'
export default class EntryAbility extends UIAbility {
  onCreate(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    const reason = launchParam.lastExitReason
    AppStorage.setOrCreate('recoverGame', reason === AbilityConstant.LastExitReason.CPP_CRASH ||
      reason === AbilityConstant.LastExitReason.JS_ERROR || reason === AbilityConstant.LastExitReason.APP_FREEZE)
  }

  async onWindowStageCreate(stage: window.WindowStage): Promise<void> {
    try {
      const main = stage.getMainWindowSync()
      await main.setWindowLayoutFullScreen(true)
      await main.setWindowSystemBarEnable([])
    } catch (err) {
      console.warn('Cannot change system bar mode', JSON.stringify(err))
    }
    try {
      await stage.loadContent('pages/Index')
    } catch(err) {
      console.error('Menu window creation failed', JSON.stringify(err))
    }
  }
}
