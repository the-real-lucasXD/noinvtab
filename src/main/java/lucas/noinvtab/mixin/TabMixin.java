package lucas.noinvtab.mixin;

import lucas.noinvtab.AbstractContainerScreenAccessor;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
abstract class ScreenMixin {
  @Shadow protected abstract void setInitialFocus(GuiEventListener target);
  
  @SuppressWarnings("ConstantValue") @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
  private void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
    if ((Object) this instanceof AbstractContainerScreen<?> containerScreen && !containerScreen.isInputCaptured()) {
      int key = event.shortcutKey();
      if (key == 9 || (key >= 1073741903 && key <= 1073741906)) {
        if (key == 9 && containerScreen instanceof AbstractRecipeBookScreen<?>) {
          ((AbstractContainerScreenAccessor) containerScreen).noinvtab$markRecipeButtonFocused();
          for (GuiEventListener child : containerScreen.children()) {
            if (child instanceof ImageButton recipeButton) {
              if (containerScreen.getFocused() != recipeButton) this.setInitialFocus(recipeButton);
              break;
            }
          }
        }
        cir.setReturnValue(false);
      }
    }
  }
}

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin implements AbstractContainerScreenAccessor {
  @Unique private boolean noinvtab$recipeButtonFocused = false;
  
  @Override @Unique public void noinvtab$markRecipeButtonFocused() {
    this.noinvtab$recipeButtonFocused = true;
  }
  
  @SuppressWarnings("ConstantValue") @Inject(method = "mouseClicked", at = @At("RETURN"))
  private void mouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
    if ((Object) this instanceof AbstractRecipeBookScreen<?> recipeScreen) {
      if (recipeScreen.isInputCaptured()) this.noinvtab$recipeButtonFocused = false;
      else if (this.noinvtab$recipeButtonFocused) {
        for (GuiEventListener child : recipeScreen.children()) {
          if (child instanceof ImageButton recipeButton) {
            if (recipeScreen.getFocused() != recipeButton) {
              recipeButton.setFocused(true);
              recipeScreen.setFocused(recipeButton);
            }
            break;
          }
        }
      }
    }
  }
}



@Mixin(AbstractWidget.class)
abstract class AbstractWidgetMixin {
  @SuppressWarnings("ConstantValue") @Inject(method = "isHighlighted", at = @At("HEAD"), cancellable = true)
  private void showFocusOutlineOnRecipeButton(CallbackInfoReturnable<Boolean> cir) {
    if (
      (Object) this instanceof ImageButton button && button.isFocused() &&
        Minecraft.getInstance().gui.screen() instanceof AbstractRecipeBookScreen<?>
    ) cir.setReturnValue(true);
  }
}

@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
  @Redirect(method = "keyPress", at = @At(
    value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V"
  ))
  private void keyPress(Minecraft instance, InputType lastInputType) {
    if (
      instance.gui.screen() instanceof AbstractContainerScreen<?> containerScreen &&
        !containerScreen.isInputCaptured()
    ) return;
    instance.setLastInputType(lastInputType);
  }
}